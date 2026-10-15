from fastapi import APIRouter
from typing import Optional
from backend.pedagogy.kurikulum import KURIKULUM_MERDEKA_FASES
from backend.rag.retriever import retriever

router = APIRouter(prefix="/api/curriculum", tags=["Curriculum"])

@router.get("/fases")
async def get_fases():
    return KURIKULUM_MERDEKA_FASES

@router.get("/search")
async def search_curriculum(q: str, fase_id: Optional[str] = None):
    results = await retriever.search(query=q, fase_id=fase_id, top_n=3)
    return {"results": results}
