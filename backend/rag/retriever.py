import json
import sqlite3
import numpy as np
from typing import List, Dict, Any, Optional

from backend.rag.database import get_connection, init_db
from backend.rag.seed_data import SEED_CURRICULUM_DATA
from backend.providers.registry import get_embedding_provider

def sync_seed_curriculum():
    """Ensures all seed curriculum chunks are seeded into SQLite and FTS5."""
    init_db()
    conn = get_connection()
    cursor = conn.cursor()
    
    for item in SEED_CURRICULUM_DATA:
        # Check if already exists
        cursor.execute("SELECT id FROM curriculum_chunks WHERE id = ?", (item["id"],))
        existing = cursor.fetchone()
        if not existing:
            cursor.execute("""
            INSERT INTO curriculum_chunks 
            (id, fase_id, topic_id, title, concept_explanation, worked_examples, misconceptions, probing_questions, embedding_json)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
            """, (
                item["id"],
                item["fase_id"],
                item["topic_id"],
                item["title"],
                item["concept_explanation"],
                item["worked_examples"],
                item["misconceptions"],
                item["probing_questions"],
                None
            ))
            # Insert into FTS5
            cursor.execute("""
            INSERT INTO fts_curriculum (id, title, concept_explanation, worked_examples, misconceptions)
            VALUES (?, ?, ?, ?, ?)
            """, (
                item["id"],
                item["title"],
                item["concept_explanation"],
                item["worked_examples"],
                item["misconceptions"]
            ))
    conn.commit()
    conn.close()

def _cosine_similarity(vec1: List[float], vec2: List[float]) -> float:
    if not vec1 or not vec2:
        return 0.0
    v1 = np.array(vec1, dtype=np.float32)
    v2 = np.array(vec2, dtype=np.float32)
    norm1 = np.linalg.norm(v1)
    norm2 = np.linalg.norm(v2)
    if norm1 == 0 or norm2 == 0:
        return 0.0
    return float(np.dot(v1, v2) / (norm1 * norm2))

class HybridCurriculumRetriever:
    """
    Hybrid retriever merging FTS5 BM25 lexical ranking and dense vector search
    via Reciprocal Rank Fusion (RRF k=60).
    """

    def __init__(self, k_rrf: int = 60):
        self.k_rrf = k_rrf
        sync_seed_curriculum()

    async def search(
        self,
        query: str,
        fase_id: Optional[str] = None,
        top_n: int = 2
    ) -> List[Dict[str, Any]]:
        conn = get_connection()
        cursor = conn.cursor()

        # 1. Sparse Lexical Search via SQLite FTS5
        # Clean query for FTS5 (keep alphanumeric words)
        clean_terms = [re_word for re_word in query.replace('"', '').replace("'", "").split() if len(re_word) > 2]
        fts_query = " OR ".join(clean_terms) if clean_terms else query.strip()
        
        sparse_ranked_ids = []
        if fts_query:
            try:
                cursor.execute("""
                SELECT id, rank FROM fts_curriculum 
                WHERE fts_curriculum MATCH ? 
                ORDER BY rank 
                LIMIT 10
                """, (fts_query,))
                for row in cursor.fetchall():
                    sparse_ranked_ids.append(row["id"])
            except Exception:
                # If MATCH syntax fails, fallback to LIKE
                cursor.execute("""
                SELECT id FROM curriculum_chunks 
                WHERE title LIKE ? OR concept_explanation LIKE ?
                LIMIT 5
                """, (f"%{query[:20]}%", f"%{query[:20]}%"))
                for row in cursor.fetchall():
                    sparse_ranked_ids.append(row["id"])

        # 2. Dense Vector Retrieval (if embeddings available or fetchable)
        dense_ranked_ids = []
        query_embedding = []
        try:
            emb_provider = get_embedding_provider()
            query_embedding = await emb_provider.embed_text(query)
        except Exception:
            query_embedding = []

        if query_embedding:
            cursor.execute("SELECT id, embedding_json FROM curriculum_chunks WHERE embedding_json IS NOT NULL")
            doc_scores = []
            for row in cursor.fetchall():
                doc_id = row["id"]
                emb_data = json.loads(row["embedding_json"])
                sim = _cosine_similarity(query_embedding, emb_data)
                doc_scores.append((doc_id, sim))
            
            doc_scores.sort(key=lambda x: x[1], reverse=True)
            dense_ranked_ids = [doc_id for doc_id, _ in doc_scores[:10]]

        # 3. Reciprocal Rank Fusion (RRF)
        # RRF_Score(d) = 1/(k + r_dense) + 1/(k + r_sparse)
        all_ids = set(sparse_ranked_ids).union(set(dense_ranked_ids))
        
        # If no genuine FTS or dense match, return empty list (prevents topic contamination)
        if not all_ids:
            conn.close()
            return []

        rrf_scores = {}
        for doc_id in all_ids:
            score = 0.0
            if doc_id in sparse_ranked_ids:
                rank_sparse = sparse_ranked_ids.index(doc_id) + 1
                score += 1.0 / (self.k_rrf + rank_sparse)
            if doc_id in dense_ranked_ids:
                rank_dense = dense_ranked_ids.index(doc_id) + 1
                score += 1.0 / (self.k_rrf + rank_dense)
            # Small boost if fase_id matches requested
            rrf_scores[doc_id] = score

        sorted_results = sorted(rrf_scores.items(), key=lambda x: x[1], reverse=True)[:top_n]
        
        chunks = []
        for doc_id, score in sorted_results:
            cursor.execute("SELECT * FROM curriculum_chunks WHERE id = ?", (doc_id,))
            row = cursor.fetchone()
            if row:
                chunks.append({
                    "id": row["id"],
                    "fase_id": row["fase_id"],
                    "topic_id": row["topic_id"],
                    "title": row["title"],
                    "concept_explanation": row["concept_explanation"],
                    "worked_examples": row["worked_examples"],
                    "misconceptions": row["misconceptions"],
                    "probing_questions": row["probing_questions"],
                    "rrf_score": score
                })

        conn.close()
        return chunks

    def format_chunk_as_context(self, chunk: Dict[str, Any]) -> str:
        return f"""[Buku SIBI: {chunk['title']}]
Konsep Inti: {chunk['concept_explanation']}
Contoh Bertahap: {chunk['worked_examples']}
Miskonsepsi Siswa: {chunk['misconceptions']}
Pertanyaan Pemantik: {chunk['probing_questions']}"""

retriever = HybridCurriculumRetriever()
