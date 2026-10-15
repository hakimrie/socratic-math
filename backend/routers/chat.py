import json
import logging
from typing import List, Optional
from fastapi import APIRouter, HTTPException, UploadFile, File, Form
from fastapi.responses import StreamingResponse
from pydantic import BaseModel

logger = logging.getLogger("socratic_math.chat")

from backend.pedagogy.guardrails import socratic_guardrail
from backend.pedagogy.socratic_engine import SocraticPromptBuilder
from backend.rag.retriever import retriever
from backend.rag.database import get_connection
from backend.providers.registry import get_llm_provider
from backend.diagnostics.tracker import DiagnosticTracker

router = APIRouter(prefix="/api/chat", tags=["Chat"])

class ChatMessage(BaseModel):
    role: str
    content: str

class ChatRequest(BaseModel):
    session_id: str
    student_name: str = "Siswa"
    fase_id: str = "fase_d"
    topic_id: Optional[str] = None
    topic_name: Optional[str] = None
    messages: List[ChatMessage]
    scaffolding_level: str = "adaptive"
    stream: bool = True

def _detect_struggle(text: str) -> bool:
    """Heuristic to detect if student expresses cognitive struggle or confusion."""
    lower = text.lower()
    keywords = [
        "bingung", "nggak tahu", "tidak paham", "susah", "pusing", "nggak ngerti", 
        "gimana ya", "salah terus", "masih bingung", "buntu", "menyerah"
    ]
    return any(k in lower for k in keywords)

@router.post("/message")
async def chat_message(req: ChatRequest):
    if not req.messages:
        raise HTTPException(status_code=400, detail="Pesan tidak boleh kosong.")

    last_user_message = req.messages[-1].content
    
    # 1. Evaluate Socratic Guardrails
    guardrail_decision = socratic_guardrail.evaluate(last_user_message)
    struggle_detected = _detect_struggle(last_user_message) or guardrail_decision.is_blocked

    # 2. If blocked by Guardrail (cheating/answer extraction attempt)
    if guardrail_decision.is_blocked:
        DiagnosticTracker.record_turn(
            session_id=req.session_id,
            student_name=req.student_name,
            fase_id=req.fase_id,
            topic_id=req.topic_id or "umum",
            role="user",
            content=last_user_message,
            has_guardrail_trigger=True,
            struggle_flag=True
        )
        DiagnosticTracker.record_turn(
            session_id=req.session_id,
            student_name=req.student_name,
            fase_id=req.fase_id,
            topic_id=req.topic_id or "umum",
            role="assistant",
            content=guardrail_decision.override_message
        )
        
        if req.stream:
            async def blocked_stream():
                yield f"data: {json.dumps({'chunk': guardrail_decision.override_message, 'guardrail_triggered': True})}\n\n"
                yield f"data: {json.dumps({'done': True, 'guardrail_triggered': True})}\n\n"
            return StreamingResponse(blocked_stream(), media_type="text/event-stream")
        else:
            return {
                "reply": guardrail_decision.override_message,
                "guardrail_triggered": True,
                "reason": guardrail_decision.reason
            }

    # 3. Retrieve grounding curriculum knowledge from SIBI
    # If the user asks a specific problem, search the question directly without forcing topic_name prefix
    search_query = last_user_message.strip() if len(last_user_message.strip()) > 15 else f"{req.topic_name or ''} {last_user_message}".strip()
    retrieved_chunks = await retriever.search(query=search_query, fase_id=req.fase_id, top_n=1)
    curriculum_context = ""
    if retrieved_chunks and retrieved_chunks[0].get("rrf_score", 0) > 0.01:
        curriculum_context = retriever.format_chunk_as_context(retrieved_chunks[0])

    # 4. Build RCTF System Instruction
    system_instruction = SocraticPromptBuilder.build_system_instruction(
        fase_id=req.fase_id,
        topic_name=req.topic_name,
        retrieved_curriculum_chunk=curriculum_context if curriculum_context else None,
        scaffolding_level=req.scaffolding_level
    )

    llm = get_llm_provider()
    
    # 5. Build Sliding Window Context for optimal SLM inference & zero context bloat
    raw_messages = [{"role": m.role, "content": m.content} for m in req.messages]
    if len(raw_messages) > 8:
        # Preserve original problem anchor (first 1-2 turns) + most recent 6 dialogue turns
        original_anchor = raw_messages[:2] if len(raw_messages) > 2 and raw_messages[0].get("role") != "user" else raw_messages[:1]
        recent_turns = raw_messages[-6:]
        bridge_turn = [{
            "role": "user",
            "content": "[Konteks: Percakapan sebelumnya telah dirangkum. Guru-Sobat dan siswa melanjutkan langkah berikutnya dari soal yang sedang dibahas.]"
        }]
        bounded_messages = original_anchor + bridge_turn + recent_turns
    else:
        bounded_messages = raw_messages

    # Record student turn
    DiagnosticTracker.record_turn(
        session_id=req.session_id,
        student_name=req.student_name,
        fase_id=req.fase_id,
        topic_id=req.topic_id or "umum",
        role="user",
        content=last_user_message,
        has_guardrail_trigger=False,
        struggle_flag=struggle_detected
    )

    if req.stream:
        async def response_stream():
            full_reply = []
            finish_reason = None
            logger.info(
                f"[Chat Stream Start] session_id={req.session_id}, provider={llm.provider_id}, "
                f"model={llm.model_name}, fase={req.fase_id}, topic={req.topic_name}"
            )
            try:
                async for item in llm.generate_stream(
                    messages=bounded_messages,
                    system_instruction=system_instruction,
                    temperature=0.35,
                    max_tokens=4096
                ):
                    if isinstance(item, dict):
                        chunk = item.get("chunk", "")
                        reasoning = item.get("reasoning", "")
                        fr = item.get("finish_reason")
                        if fr:
                            finish_reason = fr

                        if reasoning:
                            yield f"data: {json.dumps({'reasoning': reasoning})}\n\n"
                        if chunk:
                            full_reply.append(chunk)
                            yield f"data: {json.dumps({'chunk': chunk})}\n\n"
                    else:
                        full_reply.append(str(item))
                        yield f"data: {json.dumps({'chunk': str(item)})}\n\n"

            except Exception as e:
                logger.exception(f"[Chat Stream Error] session_id={req.session_id}: {e}")
                err_msg = f"\n\n[Kesalahan Komunikasi Model]: {str(e)}"
                full_reply.append(err_msg)
                yield f"data: {json.dumps({'chunk': err_msg, 'error': True, 'error_detail': str(e)})}\n\n"
            
            # Record assistant turn once stream completes
            complete_text = "".join(full_reply)
            is_truncated = finish_reason in ("length", "max_tokens", "token_limit")

            if is_truncated:
                logger.warning(
                    f"⚠️ [Chat Stream Truncated] session_id={req.session_id} hit token limit! "
                    f"finish_reason={finish_reason}, chars={len(complete_text)}"
                )
            else:
                logger.info(
                    f"[Chat Stream End] session_id={req.session_id}, chars={len(complete_text)}, "
                    f"finish_reason={finish_reason}"
                )

            DiagnosticTracker.record_turn(
                session_id=req.session_id,
                student_name=req.student_name,
                fase_id=req.fase_id,
                topic_id=req.topic_id or "umum",
                role="assistant",
                content=complete_text
            )
            yield f"data: {json.dumps({'done': True, 'finish_reason': finish_reason, 'truncated': is_truncated})}\n\n"

        return StreamingResponse(response_stream(), media_type="text/event-stream")
    else:
        try:
            logger.info(f"[Chat Generate] session_id={req.session_id}, model={llm.model_name}")
            reply = await llm.generate(
                messages=bounded_messages,
                system_instruction=system_instruction,
                temperature=0.35,
                max_tokens=4096
            )
        except Exception as e:
            logger.exception(f"[Chat Generate Error] session_id={req.session_id}: {e}")
            reply = f"Maaf, terjadi kendala teknis pada model: {str(e)}"

        DiagnosticTracker.record_turn(
            session_id=req.session_id,
            student_name=req.student_name,
            fase_id=req.fase_id,
            topic_id=req.topic_id or "umum",
            role="assistant",
            content=reply
        )
        return {"reply": reply, "guardrail_triggered": False}


@router.post("/multimodal")
async def chat_multimodal(
    session_id: str = Form(...),
    student_name: str = Form("Siswa"),
    fase_id: str = Form("fase_d"),
    topic_id: str = Form("umum"),
    topic_name: str = Form("Matematika"),
    prompt: str = Form("Bantu saya memahami soal ini langkah demi langkah."),
    file: UploadFile = File(...)
):
    """
    Multimodal entrypoint: allows students to upload a photo of handwritten
    math work or textbook problem.
    """
    contents = await file.read()
    mime_type = file.content_type or "image/jpeg"

    # Evaluate guardrail on prompt text
    guardrail_decision = socratic_guardrail.evaluate(prompt)
    if guardrail_decision.is_blocked:
        return {
            "reply": guardrail_decision.override_message,
            "guardrail_triggered": True
        }

    is_scratchpad = any(k in prompt.lower() for k in ["coretan", "papan", "langkah", "periksa"]) or "coretan" in (file.filename or "").lower()

    if is_scratchpad:
        prompt_instruction = (
            f"[Coretan Papan Tulis Matematika Siswa]\n{prompt}\n"
            "Panduan Bimbingan Sokrates untuk Evaluasi Coretan Siswa:\n"
            "1. Amati langkah perhitungan, aljabar, atau grafik yang digoreskan siswa pada gambar papan coretan ini.\n"
            "2. Apresiasi bagian atau pemisalan yang sudah tepat.\n"
            "3. Jika ada baris perhitungan atau tanda operasi yang keliru, jangan berikan jawaban akhir. Tunjukkan baris mana yang perlu diperiksa ulang dan berikan SATU pertanyaan pemantik terarah.\n"
            "4. Gunakan bahasa Indonesia bersahabat (Guru-Sobat) dan format rumus LaTeX KaTeX ($...$). DILARANG membungkus rumus matematika dengan backtick (`...`).\n"
            "5. DILARANG mencantumkan teks label braket seperti [Apresiasi/Refleksi Hangat] atau [Petunjuk Langkah]. Tuliskan kalimat mengalir yang alami."
        )
    else:
        prompt_instruction = f"[Foto Soal Matematika Siswa]\n{prompt}\nBimbing siswa langkah awal memahami soal tanpa memberikan jawaban akhir."

    system_instruction = SocraticPromptBuilder.build_system_instruction(
        fase_id=fase_id,
        topic_name=topic_name,
        scaffolding_level="level_2_langkah_awal" if is_scratchpad else "level_1_konsep"
    )

    llm = get_llm_provider()
    try:
        reply = await llm.generate_with_image(
            image_bytes=contents,
            mime_type=mime_type,
            prompt=prompt_instruction,
            system_instruction=system_instruction
        )
    except Exception as e:
        logger.exception(f"[Multimodal Error] session_id={session_id}: {e}")
        reply = f"Gagal menganalisis gambar dengan model aktif: {str(e)}"

    action_label = "Papan Coretan" if is_scratchpad else "Foto Soal"
    DiagnosticTracker.record_turn(
        session_id=session_id,
        student_name=student_name,
        fase_id=fase_id,
        topic_id=topic_id,
        role="user",
        content=f"[{action_label} Siswa]: {prompt}"
    )
    DiagnosticTracker.record_turn(
        session_id=session_id,
        student_name=student_name,
        fase_id=fase_id,
        topic_id=topic_id,
        role="assistant",
        content=reply
    )

    return {
        "reply": reply,
        "filename": file.filename
    }


@router.get("/sessions")
async def list_chat_sessions():
    """
    Returns recent student learning sessions with turns count and last message preview.
    """
    conn = get_connection()
    cursor = conn.cursor()
    cursor.execute("""
        SELECT s.session_id, s.student_name, s.fase_id, s.topic_id, s.created_at, s.updated_at, s.turns_count, s.struggles_count,
               (SELECT content FROM interaction_logs WHERE session_id = s.session_id ORDER BY turn_index DESC LIMIT 1) as last_message
        FROM student_sessions s
        ORDER BY s.updated_at DESC
        LIMIT 30
    """)
    rows = cursor.fetchall()
    sessions = [dict(r) for r in rows]
    conn.close()
    return sessions


@router.get("/sessions/{session_id}/messages")
async def get_session_messages(session_id: str):
    """
    Retrieves all conversation messages and details for a given session.
    """
    conn = get_connection()
    cursor = conn.cursor()
    cursor.execute("SELECT session_id, student_name, fase_id, topic_id FROM student_sessions WHERE session_id = ?", (session_id,))
    session = cursor.fetchone()
    if not session:
        conn.close()
        raise HTTPException(status_code=404, detail="Sesi tidak ditemukan.")
    
    cursor.execute("""
        SELECT turn_index, role, content, has_guardrail_trigger, struggle_flag, timestamp
        FROM interaction_logs
        WHERE session_id = ?
        ORDER BY turn_index ASC
    """, (session_id,))
    logs = cursor.fetchall()
    conn.close()
    return {
        "session": dict(session),
        "messages": [dict(l) for l in logs]
    }


@router.delete("/sessions/{session_id}")
async def delete_chat_session(session_id: str):
    """
    Deletes a session and its associated interaction logs.
    """
    conn = get_connection()
    cursor = conn.cursor()
    cursor.execute("DELETE FROM interaction_logs WHERE session_id = ?", (session_id,))
    cursor.execute("DELETE FROM student_sessions WHERE session_id = ?", (session_id,))
    cursor.execute("DELETE FROM teacher_alerts WHERE session_id = ?", (session_id,))
    conn.commit()
    conn.close()
    return {"success": True, "deleted_session_id": session_id}

