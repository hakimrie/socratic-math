import time
from typing import AsyncIterator, List, Dict, Any, Optional
from google import genai
from google.genai import types

from backend.providers.base import BaseLLMProvider, BaseEmbeddingProvider

class GeminiProvider(BaseLLMProvider, BaseEmbeddingProvider):
    def __init__(self, api_key: str, model_name: str = "gemini-2.5-flash", embedding_model: str = "text-embedding-004"):
        self.api_key = api_key
        self._model_name = model_name
        self.embedding_model = embedding_model
        self._client: Optional[genai.Client] = None
        if self.api_key:
            self._client = genai.Client(api_key=self.api_key)

    @property
    def provider_id(self) -> str:
        return "gemini"

    @property
    def model_name(self) -> str:
        return self._model_name

    def _get_client(self) -> genai.Client:
        if not self._client:
            if not self.api_key:
                raise ValueError("GEMINI_API_KEY belum disetel. Silakan masukkan API Key di menu Pengaturan.")
            self._client = genai.Client(api_key=self.api_key)
        return self._client

    def _convert_messages(self, messages: List[Dict[str, str]]) -> List[types.Content]:
        contents = []
        for msg in messages:
            role = "user" if msg["role"] == "user" else "model"
            contents.append(
                types.Content(
                    role=role,
                    parts=[types.Part.from_text(text=msg["content"])]
                )
            )
        return contents

    async def generate(
        self,
        messages: List[Dict[str, str]],
        system_instruction: str,
        temperature: float = 0.4,
        max_tokens: int = 2048
    ) -> str:
        client = self._get_client()
        contents = self._convert_messages(messages)
        config = types.GenerateContentConfig(
            system_instruction=system_instruction,
            temperature=temperature,
            max_output_tokens=max_tokens
        )
        response = await client.aio.models.generate_content(
            model=self._model_name,
            contents=contents,
            config=config
        )
        return response.text or ""

    async def generate_stream(
        self,
        messages: List[Dict[str, str]],
        system_instruction: str,
        temperature: float = 0.4,
        max_tokens: int = 2048
    ) -> AsyncIterator[Dict[str, Any]]:
        client = self._get_client()
        contents = self._convert_messages(messages)
        config = types.GenerateContentConfig(
            system_instruction=system_instruction,
            temperature=temperature,
            max_output_tokens=max_tokens
        )
        stream = await client.aio.models.generate_content_stream(
            model=self._model_name,
            contents=contents,
            config=config
        )
        finish_reason = None
        async for chunk in stream:
            text = chunk.text or ""
            if hasattr(chunk, "candidates") and chunk.candidates:
                cand = chunk.candidates[0]
                if hasattr(cand, "finish_reason") and cand.finish_reason:
                    finish_reason = str(cand.finish_reason).lower()
            yield {
                "chunk": text,
                "reasoning": "",
                "finish_reason": finish_reason
            }

    async def generate_with_image(
        self,
        image_bytes: bytes,
        mime_type: str,
        prompt: str,
        system_instruction: str,
        temperature: float = 0.4
    ) -> str:
        client = self._get_client()
        parts = [
            types.Part.from_bytes(data=image_bytes, mime_type=mime_type),
            types.Part.from_text(text=prompt)
        ]
        config = types.GenerateContentConfig(
            system_instruction=system_instruction,
            temperature=temperature,
            max_output_tokens=1000
        )
        response = await client.aio.models.generate_content(
            model=self._model_name,
            contents=parts,
            config=config
        )
        return response.text or ""

    async def embed_text(self, text: str) -> List[float]:
        client = self._get_client()
        response = await client.aio.models.embed_content(
            model=self.embedding_model,
            contents=text
        )
        # response.embeddings is a list of ContentEmbedding objects with values
        if response.embeddings and len(response.embeddings) > 0:
            return response.embeddings[0].values
        return []

    async def embed_batch(self, texts: List[str]) -> List[List[float]]:
        client = self._get_client()
        results = []
        for text in texts:
            emb = await self.embed_text(text)
            results.append(emb)
        return results

    async def test_connection(self) -> Dict[str, Any]:
        start = time.perf_counter()
        try:
            client = self._get_client()
            response = await client.aio.models.generate_content(
                model=self._model_name,
                contents="Tes koneksi. Jawab singkat: OK",
                config=types.GenerateContentConfig(max_output_tokens=10)
            )
            elapsed_ms = (time.perf_counter() - start) * 1000
            return {
                "success": True,
                "provider": "gemini",
                "model": self._model_name,
                "latency_ms": round(elapsed_ms, 2),
                "reply": response.text.strip() if response.text else "OK"
            }
        except Exception as e:
            elapsed_ms = (time.perf_counter() - start) * 1000
            return {
                "success": False,
                "provider": "gemini",
                "model": self._model_name,
                "latency_ms": round(elapsed_ms, 2),
                "error": str(e)
            }
