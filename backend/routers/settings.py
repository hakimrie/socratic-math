from fastapi import APIRouter, HTTPException
from pydantic import BaseModel
from typing import Optional, Dict, Any

from backend.config import settings, update_settings
from backend.providers.registry import reload_providers, get_llm_provider
from backend.providers.gemini_provider import GeminiProvider
from backend.providers.local_slm_provider import LocalSLMProvider

router = APIRouter(prefix="/api/settings", tags=["Settings"])

class SettingsUpdateRequest(BaseModel):
    llm_provider: Optional[str] = None
    gemini_api_key: Optional[str] = None
    gemini_model: Optional[str] = None
    gemini_embedding_model: Optional[str] = None
    local_slm_base_url: Optional[str] = None
    local_slm_model: Optional[str] = None
    local_slm_embedding_model: Optional[str] = None

class TestConnectionRequest(BaseModel):
    provider: str  # 'gemini' or 'local_slm'
    api_key: Optional[str] = None
    model: Optional[str] = None
    base_url: Optional[str] = None

@router.get("")
async def get_current_settings():
    def mask_key(k: str) -> str:
        if not k:
            return ""
        if len(k) <= 8:
            return "****"
        return k[:4] + "...." + k[-4:]

    return {
        "llm_provider": settings.llm_provider,
        "gemini_api_key_masked": mask_key(settings.gemini_api_key),
        "has_gemini_key": bool(settings.gemini_api_key),
        "gemini_model": settings.gemini_model,
        "gemini_embedding_model": settings.gemini_embedding_model,
        "local_slm_base_url": settings.local_slm_base_url,
        "local_slm_model": settings.local_slm_model,
        "local_slm_embedding_model": settings.local_slm_embedding_model,
    }

@router.post("")
async def save_settings(req: SettingsUpdateRequest):
    update_data = {}
    if req.llm_provider is not None:
        update_data["llm_provider"] = req.llm_provider
    if req.gemini_api_key is not None:
        update_data["gemini_api_key"] = req.gemini_api_key
    if req.gemini_model is not None:
        update_data["gemini_model"] = req.gemini_model
    if req.gemini_embedding_model is not None:
        update_data["gemini_embedding_model"] = req.gemini_embedding_model
    if req.local_slm_base_url is not None:
        update_data["local_slm_base_url"] = req.local_slm_base_url
    if req.local_slm_model is not None:
        update_data["local_slm_model"] = req.local_slm_model
    if req.local_slm_embedding_model is not None:
        update_data["local_slm_embedding_model"] = req.local_slm_embedding_model

    new_cfg = update_settings(update_data)
    reload_providers()
    return {"success": True, "provider": new_cfg.llm_provider}

@router.post("/test-connection")
async def test_connection(req: TestConnectionRequest):
    if req.provider == "gemini":
        key = req.api_key if req.api_key is not None else settings.gemini_api_key
        model = req.model or settings.gemini_model
        provider = GeminiProvider(api_key=key, model_name=model)
        result = await provider.test_connection()
        return result
    elif req.provider == "local_slm":
        url = req.base_url or settings.local_slm_base_url
        model = req.model or settings.local_slm_model
        provider = LocalSLMProvider(base_url=url, model_name=model)
        result = await provider.test_connection()
        return result
    else:
        raise HTTPException(status_code=400, detail="Provider tidak dikenal.")
