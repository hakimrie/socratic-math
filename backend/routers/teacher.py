from fastapi import APIRouter, HTTPException
from pydantic import BaseModel
from typing import Dict, Any, Optional

from backend.diagnostics.tracker import DiagnosticTracker
from backend.diagnostics.copilot import TeacherCopilot

router = APIRouter(prefix="/api/teacher", tags=["Teacher"])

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
