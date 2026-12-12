import os
import httpx
from fastapi import APIRouter, Depends, Header, HTTPException
from pydantic import BaseModel
from typing import Dict, Any, Optional

from backend.diagnostics.tracker import DiagnosticTracker
from backend.diagnostics.copilot import TeacherCopilot


async def verify_teacher_token(authorization: Optional[str] = Header(default=None)):
    """Verify Firebase ID token on teacher routes when FIREBASE_WEB_API_KEY is configured."""
    firebase_api_key = os.getenv("FIREBASE_WEB_API_KEY", "").strip()
    require_auth = os.getenv("REQUIRE_TEACHER_AUTH", "false").lower() in ("true", "1")

    if not firebase_api_key and not require_auth:
        return None

    if not authorization or not authorization.startswith("Bearer "):
        raise HTTPException(status_code=401, detail="Autentikasi guru diperlukan (Bearer token tidak ditemukan).")

    id_token = authorization.split(" ", 1)[1].strip()
    if not id_token:
        raise HTTPException(status_code=401, detail="Token autentikasi tidak valid.")

    if firebase_api_key:
        async with httpx.AsyncClient(timeout=8.0) as client:
            resp = await client.post(
                f"https://identitytoolkit.googleapis.com/v1/accounts:lookup?key={firebase_api_key}",
                json={"idToken": id_token},
            )
        if resp.status_code != 200:
            raise HTTPException(status_code=401, detail="Sesi guru tidak valid atau telah kedaluwarsa.")
        users = resp.json().get("users", [])
        if not users:
            raise HTTPException(status_code=401, detail="Akun pengguna tidak ditemukan.")
        return users[0]

    return {"token_present": True}


router = APIRouter(
    prefix="/api/teacher",
    tags=["Teacher"],
    dependencies=[Depends(verify_teacher_token)],
)

class CopilotRequest(BaseModel):
    fase_id: str
    topic_name: str
    request_type: str = "Modul Ajar Berdiferensiasi"
    max_tokens: Optional[int] = 4096

@router.get("/overview")
async def get_overview():
    return DiagnosticTracker.get_overview_stats()

@router.get("/alerts")
async def get_alerts():
    return DiagnosticTracker.get_teacher_alerts()

@router.post("/alerts/{alert_id}/resolve")
async def resolve_alert(alert_id: int):
    success = DiagnosticTracker.resolve_alert(alert_id)
    return {"success": success}

@router.get("/heatmap")
async def get_heatmap():
    return DiagnosticTracker.get_misconception_heatmap()

@router.post("/copilot")
async def generate_lesson(req: CopilotRequest):
    try:
        content = await TeacherCopilot.generate_lesson_material(
            fase_id=req.fase_id,
            topic_name=req.topic_name,
            request_type=req.request_type,
            max_tokens=req.max_tokens or 4096
        )
        return {"content": content}
    except Exception as e:
        raise HTTPException(status_code=500, detail=str(e))
