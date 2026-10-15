from datetime import datetime
from typing import Dict, List, Any, Optional
from backend.rag.database import get_connection

class DiagnosticTracker:
    """
    Tracks student cognitive struggle patterns, detects conversational failure modes,
    and publishes alerts to the Teacher Diagnostic Dashboard.
    """

    @classmethod
    def record_turn(
        cls,
        session_id: str,
        student_name: str,
        fase_id: str,
        topic_id: str,
        role: str,
        content: str,
        has_guardrail_trigger: bool = False,
        struggle_flag: bool = False
    ) -> None:
        conn = get_connection()
        cursor = conn.cursor()

        # Ensure session exists or update
        cursor.execute("SELECT turns_count, struggles_count FROM student_sessions WHERE session_id = ?", (session_id,))
        session = cursor.fetchone()
        
        now_str = datetime.utcnow().isoformat()
        if not session:
            cursor.execute("""
            INSERT INTO student_sessions (session_id, student_name, fase_id, topic_id, created_at, updated_at, turns_count, struggles_count, status)
            VALUES (?, ?, ?, ?, ?, ?, 1, ?, 'active')
            """, (session_id, student_name, fase_id, topic_id, now_str, now_str, 1 if struggle_flag else 0))
            turn_index = 1
        else:
            new_turns = session["turns_count"] + 1
            new_struggles = session["struggles_count"] + (1 if struggle_flag else 0)
            cursor.execute("""
            UPDATE student_sessions 
            SET updated_at = ?, turns_count = ?, struggles_count = ?, topic_id = ?
            WHERE session_id = ?
            """, (now_str, new_turns, new_struggles, topic_id, session_id))
            turn_index = new_turns

        cursor.execute("""
        INSERT INTO interaction_logs 
        (session_id, turn_index, role, content, has_guardrail_trigger, struggle_flag)
        VALUES (?, ?, ?, ?, ?, ?)
        """, (
            session_id,
            turn_index,
            role,
            content,
            1 if has_guardrail_trigger else 0,
            1 if struggle_flag else 0
        ))

        # Check if alert condition is triggered
        if has_guardrail_trigger:
            cursor.execute("""
            INSERT INTO teacher_alerts (session_id, student_name, fase_id, topic_id, alert_type, description)
            VALUES (?, ?, ?, ?, 'answer_extraction', ?)
            """, (
                session_id,
                student_name,
                fase_id,
                topic_id,
                f"Siswa meminta jawaban instan / bypass proses berpikir pada topik {topic_id}."
            ))

        # Check if student has >= 3 struggles in session
        if struggle_flag:
            cursor.execute("""
            SELECT COUNT(*) as count FROM interaction_logs 
            WHERE session_id = ? AND struggle_flag = 1
            """, (session_id,))
            sc = cursor.fetchone()
            if sc and sc["count"] >= 3:
                # Check if alert already raised recently
                cursor.execute("""
                SELECT id FROM teacher_alerts 
                WHERE session_id = ? AND alert_type = 'cognitive_loop' AND resolved = 0
                """, (session_id,))
                if not cursor.fetchone():
                    cursor.execute("""
                    INSERT INTO teacher_alerts (session_id, student_name, fase_id, topic_id, alert_type, description)
                    VALUES (?, ?, ?, ?, 'cognitive_loop', ?)
                    """, (
                        session_id,
                        student_name,
                        fase_id,
                        topic_id,
                        f"Siswa terdeteksi kesulitan berulang ({sc['count']} kali) pada topik {topic_id}. Perlu intervensi guru langsung."
                    ))

        conn.commit()
        conn.close()

    @classmethod
    def get_teacher_alerts(cls, limit: int = 20) -> List[Dict[str, Any]]:
        conn = get_connection()
        cursor = conn.cursor()
        cursor.execute("""
        SELECT * FROM teacher_alerts 
        ORDER BY timestamp DESC 
        LIMIT ?
        """, (limit,))
        alerts = [dict(row) for row in cursor.fetchall()]
        conn.close()
        return alerts

    @classmethod
    def resolve_alert(cls, alert_id: int) -> bool:
        conn = get_connection()
        cursor = conn.cursor()
        cursor.execute("UPDATE teacher_alerts SET resolved = 1 WHERE id = ?", (alert_id,))
        conn.commit()
        conn.close()
        return True

    @classmethod
    def get_misconception_heatmap(cls) -> List[Dict[str, Any]]:
        conn = get_connection()
        cursor = conn.cursor()
        cursor.execute("""
        SELECT 
            fase_id, 
            topic_id, 
            COUNT(*) as total_struggles,
            SUM(has_guardrail_trigger) as cheat_attempts
        FROM interaction_logs
        JOIN student_sessions ON interaction_logs.session_id = student_sessions.session_id
        WHERE interaction_logs.struggle_flag = 1 OR interaction_logs.has_guardrail_trigger = 1
        GROUP BY fase_id, topic_id
        ORDER BY total_struggles DESC
        """)
        rows = [dict(row) for row in cursor.fetchall()]
        conn.close()
        return rows

    @classmethod
    def get_overview_stats(cls) -> Dict[str, Any]:
        conn = get_connection()
        cursor = conn.cursor()
        
        cursor.execute("SELECT COUNT(*) as c FROM student_sessions")
        total_sessions = cursor.fetchone()["c"]
        
        cursor.execute("SELECT COUNT(*) as c FROM interaction_logs WHERE role = 'user'")
        total_student_turns = cursor.fetchone()["c"]
        
        cursor.execute("SELECT COUNT(*) as c FROM teacher_alerts WHERE resolved = 0")
        active_alerts = cursor.fetchone()["c"]

        cursor.execute("SELECT COUNT(*) as c FROM interaction_logs WHERE struggle_flag = 1")
        total_struggles = cursor.fetchone()["c"]

        conn.close()
        return {
            "total_sessions": total_sessions,
            "total_student_turns": total_student_turns,
            "active_alerts": active_alerts,
            "total_struggles": total_struggles
        }

tracker = DiagnosticTracker()
