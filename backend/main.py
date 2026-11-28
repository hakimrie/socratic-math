from pathlib import Path
from fastapi import FastAPI
from fastapi.staticfiles import StaticFiles
from fastapi.middleware.cors import CORSMiddleware
from fastapi.responses import FileResponse

from backend.config import settings, BASE_DIR
from backend.rag.retriever import sync_seed_curriculum
from backend.routers.chat import router as chat_router
from backend.routers.teacher import router as teacher_router
from backend.routers.curriculum import router as curriculum_router
from backend.routers.settings import router as settings_router

app = FastAPI(
    title="Guru-Sobat: Socratic Math AI (Nusantara Edu-Edge)",
    description="Aplikasi Tutor Matematika Berbasis Socratic Pedagogy untuk Kurikulum Merdeka Indonesia",
    version="1.0.0"
)

# CORS Middleware
app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"],
    allow_credentials=True,
    allow_methods=["*"],
    allow_headers=["*"],
)

# Include Routers
app.include_router(chat_router)
app.include_router(teacher_router)
app.include_router(curriculum_router)
app.include_router(settings_router)

# Mount Frontend Static Directory (supports both /static/... and relative ./vendor, ./css, ./js paths)
FRONTEND_DIR = BASE_DIR / "frontend"
if FRONTEND_DIR.exists():
    app.mount("/static", StaticFiles(directory=str(FRONTEND_DIR)), name="static")
    for subdir in ("vendor", "css", "js"):
        sub_path = FRONTEND_DIR / subdir
        if sub_path.exists():
            app.mount(f"/{subdir}", StaticFiles(directory=str(sub_path)), name=subdir)

    @app.get("/")
    async def serve_index():
        return FileResponse(FRONTEND_DIR / "index.html")

@app.on_event("startup")
async def startup_event():
    sync_seed_curriculum()
    print("🚀 [Guru-Sobat] Database & Kurikulum Merdeka synced.")
    print(f"🔧 [Guru-Sobat] Active LLM Provider: {settings.llm_provider}")

@app.get("/api/health")
async def health_check():
    return {
        "status": "healthy",
        "app": "Guru-Sobat",
        "provider": settings.llm_provider
    }

if __name__ == "__main__":
    import uvicorn
    uvicorn.run("backend.main:app", host=settings.host, port=settings.port, reload=settings.debug)
