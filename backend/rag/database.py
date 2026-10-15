import sqlite3
import json
from pathlib import Path
from typing import Optional, List, Dict, Any
from backend.config import DB_PATH

def get_connection() -> sqlite3.Connection:
    conn = sqlite3.connect(DB_PATH)
    conn.row_factory = sqlite3.Row
    return conn

def init_db():
    conn = get_connection()
    cursor = conn.cursor()
    
    # 1. Main curriculum chunks table
    cursor.execute("""
    CREATE TABLE IF NOT EXISTS curriculum_chunks (
        id TEXT PRIMARY KEY,
        fase_id TEXT NOT NULL,
        topic_id TEXT NOT NULL,
        title TEXT NOT NULL,
        concept_explanation TEXT NOT NULL,
        worked_examples TEXT NOT NULL,
        misconceptions TEXT NOT NULL,
        probing_questions TEXT NOT NULL,
        embedding_json TEXT
    );
    """)

    # 2. FTS5 table for fast BM25 lexical search
    cursor.execute("""
    CREATE VIRTUAL TABLE IF NOT EXISTS fts_curriculum USING fts5(
        id UNINDEXED,
        title,
        concept_explanation,
        worked_examples,
        misconceptions,
        tokenize = 'unicode61'
    );
    """)

    # 3. Student sessions table
    cursor.execute("""
    CREATE TABLE IF NOT EXISTS student_sessions (
        session_id TEXT PRIMARY KEY,
        student_name TEXT NOT NULL,
        fase_id TEXT NOT NULL,
        topic_id TEXT,
        created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
        updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
        turns_count INTEGER DEFAULT 0,
        struggles_count INTEGER DEFAULT 0,
        status TEXT DEFAULT 'active'
    );
    """)

    # 4. Turn-by-turn interaction logs
    cursor.execute("""
    CREATE TABLE IF NOT EXISTS interaction_logs (
        id INTEGER PRIMARY KEY AUTOINCREMENT,
        session_id TEXT NOT NULL,
        turn_index INTEGER NOT NULL,
        role TEXT NOT NULL,
        content TEXT NOT NULL,
        has_guardrail_trigger INTEGER DEFAULT 0,
        struggle_flag INTEGER DEFAULT 0,
        timestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
        FOREIGN KEY (session_id) REFERENCES student_sessions(session_id)
    );
    """)

    # 5. Teacher diagnostic alerts table
    cursor.execute("""
    CREATE TABLE IF NOT EXISTS teacher_alerts (
        id INTEGER PRIMARY KEY AUTOINCREMENT,
        session_id TEXT NOT NULL,
        student_name TEXT NOT NULL,
        fase_id TEXT NOT NULL,
        topic_id TEXT,
        alert_type TEXT NOT NULL,
        description TEXT NOT NULL,
        timestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
        resolved INTEGER DEFAULT 0
    );
    """)

    conn.commit()
    conn.close()

if __name__ == "__main__":
    init_db()
    print("Database initialized successfully at", DB_PATH)
