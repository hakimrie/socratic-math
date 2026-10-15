from typing import Dict, Any
from backend.pedagogy.socratic_engine import SocraticPromptBuilder
from backend.providers.registry import get_llm_provider
from backend.rag.retriever import retriever

class TeacherCopilot:
    @classmethod
    async def generate_lesson_material(
        cls,
        fase_id: str,
        topic_name: str,
        request_type: str = "Modul Ajar Berdiferensiasi",
        max_tokens: int = 4096
    ) -> str:
        # Retrieve relevant SIBI textbook chunks for factual grounding
        chunks = await retriever.search(query=topic_name, fase_id=fase_id, top_n=2)
        curriculum_context = ""
        if chunks:
            curriculum_context = "\n".join([retriever.format_chunk_as_context(c) for c in chunks])

        system_prompt = SocraticPromptBuilder.build_teacher_copilot_prompt(
            topic=topic_name,
            fase_id=fase_id,
            request_type=request_type
        )

        user_content = f"""Tolong buatkan {request_type} untuk topik matematika '{topic_name}'.
Gunakan rujukan materi SIBI Kemendikdasmen berikut:
{curriculum_context}

Format dokumen dengan struktur rapi, bahasa profesional, dan rumusan tujuan pembelajaran yang terukur.
Pastikan dokumen DITULIS LENGKAP hingga selesai tuntas (termasuk rubrik asesmen, diferensiasi proses/konten/produk, dan instrumen refleksi) tanpa terpotong di tengah jalan."""

        messages = [{"role": "user", "content": user_content}]
        llm = get_llm_provider()
        return await llm.generate(
            messages=messages,
            system_instruction=system_prompt,
            temperature=0.3,
            max_tokens=max_tokens
        )

copilot = TeacherCopilot()
