from abc import ABC, abstractmethod
from typing import AsyncIterator, List, Dict, Any, Optional

class BaseLLMProvider(ABC):
    @property
    @abstractmethod
    def provider_id(self) -> str:
        """Identifier for the provider (e.g. 'gemini', 'local_slm')."""
        pass

    @property
    @abstractmethod
    def model_name(self) -> str:
        """Name of the underlying model (e.g. 'gemini-3.8-flash', 'gemma-2-2b-it')."""
        pass

    @abstractmethod
    async def generate(
        self,
        messages: List[Dict[str, str]],
        system_instruction: str,
        temperature: float = 0.4,
        max_tokens: int = 2048
    ) -> str:
        """Generate a complete text response."""
        pass

    @abstractmethod
    async def generate_stream(
        self,
        messages: List[Dict[str, str]],
        system_instruction: str,
        temperature: float = 0.4,
        max_tokens: int = 2048
    ) -> AsyncIterator[Any]:
        """Stream chunks or event dicts of the text response."""
        pass

    @abstractmethod
    async def generate_with_image(
        self,
        image_bytes: bytes,
        mime_type: str,
        prompt: str,
        system_instruction: str,
        temperature: float = 0.4
    ) -> str:
        """Generate text from an uploaded math problem image (multimodal)."""
        pass

    @abstractmethod
    async def test_connection(self) -> Dict[str, Any]:
        """Verify model connectivity and benchmark latency."""
        pass


class BaseEmbeddingProvider(ABC):
    @property
    @abstractmethod
    def provider_id(self) -> str:
        pass

    @abstractmethod
    async def embed_text(self, text: str) -> List[float]:
        """Generate vector embedding for single text."""
        pass

    @abstractmethod
    async def embed_batch(self, texts: List[str]) -> List[List[float]]:
        """Generate vector embeddings for a list of texts."""
        pass
