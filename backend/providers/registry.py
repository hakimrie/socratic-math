from typing import Tuple
from backend.config import settings
from backend.providers.base import BaseLLMProvider, BaseEmbeddingProvider
from backend.providers.gemini_provider import GeminiProvider
from backend.providers.local_slm_provider import LocalSLMProvider

_current_llm_provider: BaseLLMProvider = None
_current_embedding_provider: BaseEmbeddingProvider = None

def get_providers() -> Tuple[BaseLLMProvider, BaseEmbeddingProvider]:
    global _current_llm_provider, _current_embedding_provider
    provider_type = settings.llm_provider.lower().strip()
    
    if provider_type == "local_slm":
        provider = LocalSLMProvider(
            base_url=settings.local_slm_base_url,
            model_name=settings.local_slm_model,
            embedding_model=settings.local_slm_embedding_model,
            num_ctx=settings.local_slm_num_ctx
        )
        _current_llm_provider = provider
        _current_embedding_provider = provider
    else:
        # Default to Gemini Frontier
        provider = GeminiProvider(
            api_key=settings.gemini_api_key,
            model_name=settings.gemini_model,
            embedding_model=settings.gemini_embedding_model
        )
        _current_llm_provider = provider
        _current_embedding_provider = provider
        
    return _current_llm_provider, _current_embedding_provider

def get_llm_provider() -> BaseLLMProvider:
    llm, _ = get_providers()
    return llm

def get_embedding_provider() -> BaseEmbeddingProvider:
    _, emb = get_providers()
    return emb

def reload_providers():
    global _current_llm_provider, _current_embedding_provider
    _current_llm_provider = None
    _current_embedding_provider = None
    return get_providers()
