import os
from pathlib import Path
from pydantic import BaseModel
from dotenv import load_dotenv

# Base paths
BASE_DIR = Path(__file__).resolve().parent.parent
DATA_DIR = BASE_DIR / "data"
DATA_DIR.mkdir(exist_ok=True)
DB_PATH = DATA_DIR / "socratic_math.db"
ENV_PATH = BASE_DIR / ".env"

load_dotenv(dotenv_path=ENV_PATH)

class Settings(BaseModel):
    llm_provider: str = os.getenv("LLM_PROVIDER", "gemini")
    
    # Gemini Frontier Config
    gemini_api_key: str = os.getenv("GEMINI_API_KEY", "")
    gemini_model: str = os.getenv("GEMINI_MODEL", "gemini-2.5-flash")
    gemini_embedding_model: str = os.getenv("GEMINI_EMBEDDING_MODEL", "text-embedding-004")
    
    # Local SLM Config (Gemma / Sahabat-AI via Ollama / llama.cpp / OpenAI-compatible endpoint)
    local_slm_base_url: str = os.getenv("LOCAL_SLM_BASE_URL", "http://127.0.0.1:11434/v1")
    local_slm_model: str = os.getenv("LOCAL_SLM_MODEL", "gemma-2-2b-it")
    local_slm_embedding_model: str = os.getenv("LOCAL_SLM_EMBEDDING_MODEL", "embeddinggemma-2")
    local_slm_num_ctx: int = int(os.getenv("LOCAL_SLM_NUM_CTX", "32768"))
    
    # App Settings
    host: str = os.getenv("HOST", "0.0.0.0")
    port: int = int(os.getenv("PORT", "8000"))
    debug: bool = os.getenv("DEBUG", "true").lower() in ("true", "1")

settings = Settings()

def update_settings(new_data: dict) -> Settings:
    # Mutate the existing settings instance in-place
    for k, v in new_data.items():
        if hasattr(settings, k):
            setattr(settings, k, v)
    
    # Optionally persist key settings back to .env
    try:
        env_lines = []
        if ENV_PATH.exists():
            with open(ENV_PATH, "r", encoding="utf-8") as f:
                env_lines = f.readlines()
        
        updates = {
            "LLM_PROVIDER": settings.llm_provider,
            "GEMINI_API_KEY": settings.gemini_api_key,
            "GEMINI_MODEL": settings.gemini_model,
            "GEMINI_EMBEDDING_MODEL": settings.gemini_embedding_model,
            "LOCAL_SLM_BASE_URL": settings.local_slm_base_url,
            "LOCAL_SLM_MODEL": settings.local_slm_model,
            "LOCAL_SLM_EMBEDDING_MODEL": settings.local_slm_embedding_model,
            "LOCAL_SLM_NUM_CTX": str(settings.local_slm_num_ctx),
        }
        
        found_keys = set()
        new_lines = []
        for line in env_lines:
            stripped = line.strip()
            if "=" in stripped and not stripped.startswith("#"):
                key = stripped.split("=", 1)[0].strip()
                if key in updates:
                    new_lines.append(f"{key}={updates[key]}\n")
                    found_keys.add(key)
                    continue
            new_lines.append(line)
            
        for key, val in updates.items():
            if key not in found_keys:
                new_lines.append(f"{key}={val}\n")
                
        with open(ENV_PATH, "w", encoding="utf-8") as f:
            f.writelines(new_lines)
    except Exception as e:
        print(f"Warning: Failed to persist .env: {e}")
        
    return settings
