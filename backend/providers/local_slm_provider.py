import json
import base64
import time
from typing import AsyncIterator, List, Dict, Any, Optional
import httpx

from backend.providers.base import BaseLLMProvider, BaseEmbeddingProvider

class LocalSLMProvider(BaseLLMProvider, BaseEmbeddingProvider):
    """
    Provider for local Small Language Models (e.g., Google Gemma 2, Gemma 4, Sahabat-AI)
    hosted via Ollama, llama.cpp, vLLM, or any OpenAI-compatible edge server.
    """
    def __init__(
        self,
        base_url: str = "http://127.0.0.1:11434/v1",
        model_name: str = "gemma-2-2b-it",
        embedding_model: str = "embeddinggemma-2",
        num_ctx: int = 32768
    ):
        self.base_url = base_url.rstrip("/")
        self._model_name = model_name
        self.embedding_model = embedding_model
        self.num_ctx = num_ctx

    @property
    def provider_id(self) -> str:
        return "local_slm"

    @property
    def model_name(self) -> str:
        return self._model_name

    def _build_payload_messages(
        self,
        messages: List[Dict[str, str]],
        system_instruction: str
    ) -> List[Dict[str, Any]]:
        payload = [{"role": "system", "content": system_instruction}]
        for msg in messages:
            payload.append({
                "role": msg.get("role", "user"),
                "content": msg.get("content", "")
            })
        return payload

    async def generate(
        self,
        messages: List[Dict[str, str]],
        system_instruction: str,
        temperature: float = 0.4,
        max_tokens: int = 4096
    ) -> str:
        url = f"{self.base_url}/chat/completions"
        payload = {
            "model": self._model_name,
            "messages": self._build_payload_messages(messages, system_instruction),
            "temperature": temperature,
            "max_tokens": max_tokens,
            "options": {
                "num_ctx": self.num_ctx
            },
            "stream": False
        }
        async with httpx.AsyncClient(timeout=240.0) as client:
            response = await client.post(url, json=payload)
            response.raise_for_status()
            data = response.json()
            choice = data["choices"][0]
            message = choice.get("message", {})
            content = message.get("content") or ""
            # Fallback for models that output answer in reasoning field
            if not content.strip() and (message.get("reasoning") or message.get("reasoning_content")):
                content = message.get("reasoning") or message.get("reasoning_content") or ""
            return content

    async def generate_stream(
        self,
        messages: List[Dict[str, str]],
        system_instruction: str,
        temperature: float = 0.4,
        max_tokens: int = 4096
    ) -> AsyncIterator[Dict[str, Any]]:
        url = f"{self.base_url}/chat/completions"
        payload = {
            "model": self._model_name,
            "messages": self._build_payload_messages(messages, system_instruction),
            "temperature": temperature,
            "max_tokens": max_tokens,
            "options": {
                "num_ctx": self.num_ctx
            },
            "stream": True
        }
        has_yielded_content = False
        accumulated_reasoning = []
        finish_reason = None

        async with httpx.AsyncClient(timeout=240.0) as client:
            async with client.stream("POST", url, json=payload) as response:
                response.raise_for_status()
                async for line in response.aiter_lines():
                    if not line:
                        continue
                    if line.startswith("data: "):
                        data_str = line[6:].strip()
                        if data_str == "[DONE]":
                            break
                        try:
                            parsed = json.loads(data_str)
                            choice = parsed.get("choices", [{}])[0]
                            finish = choice.get("finish_reason")
                            if finish:
                                finish_reason = finish

                            delta = choice.get("delta", {})
                            content = delta.get("content", "")
                            reasoning = delta.get("reasoning", "") or delta.get("reasoning_content", "")
                            
                            if reasoning:
                                accumulated_reasoning.append(reasoning)

                            if content:
                                has_yielded_content = True
                                yield {
                                    "chunk": content,
                                    "reasoning": reasoning,
                                    "finish_reason": finish_reason
                                }
                            elif reasoning:
                                yield {
                                    "chunk": "",
                                    "reasoning": reasoning,
                                    "finish_reason": finish_reason
                                }
                        except json.JSONDecodeError:
                            continue

                # Fallback: if model only produced reasoning tokens and zero visible content
                if not has_yielded_content and accumulated_reasoning:
                    fallback_text = "".join(accumulated_reasoning)
                    yield {
                        "chunk": fallback_text,
                        "reasoning": "",
                        "finish_reason": finish_reason
                    }
                
                # Emit final finish reason if not already sent with chunk
                if finish_reason:
                    yield {
                        "chunk": "",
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
        b64_image = base64.b64encode(image_bytes).decode("utf-8")
        url = f"{self.base_url}/chat/completions"
        payload = {
            "model": self._model_name,
            "messages": [
                {"role": "system", "content": system_instruction},
                {
                    "role": "user",
                    "content": [
                        {"type": "text", "text": prompt},
                        {
                            "type": "image_url",
                            "image_url": {
                                "url": f"data:{mime_type};base64,{b64_image}"
                            }
                        }
                    ]
                }
            ],
            "temperature": temperature,
            "max_tokens": 2048,
            "stream": False
        }
        async with httpx.AsyncClient(timeout=90.0) as client:
            response = await client.post(url, json=payload)
            response.raise_for_status()
            data = response.json()
            choice = data["choices"][0]
            message = choice.get("message", {})
            content = message.get("content") or ""
            if not content.strip() and (message.get("reasoning") or message.get("reasoning_content")):
                content = message.get("reasoning") or message.get("reasoning_content") or ""
            return content

    async def embed_text(self, text: str) -> List[float]:
        url = f"{self.base_url}/embeddings"
        payload = {
            "model": self.embedding_model,
            "input": text
        }
        try:
            async with httpx.AsyncClient(timeout=30.0) as client:
                response = await client.post(url, json=payload)
                if response.status_code == 200:
                    data = response.json()
                    if "data" in data and len(data["data"]) > 0:
                        return data["data"][0]["embedding"]
        except Exception:
            pass
        return []

    async def embed_batch(self, texts: List[str]) -> List[List[float]]:
        results = []
        for text in texts:
            emb = await self.embed_text(text)
            results.append(emb)
        return results

    async def test_connection(self) -> Dict[str, Any]:
        start = time.perf_counter()
        try:
            url = f"{self.base_url}/models"
            async with httpx.AsyncClient(timeout=5.0) as client:
                response = await client.get(url)
                response.raise_for_status()
                data = response.json()
                models = [m.get("id") or m.get("name") for m in data.get("data", data.get("models", []))]
                elapsed_ms = (time.perf_counter() - start) * 1000
                return {
                    "success": True,
                    "provider": "local_slm",
                    "model": self._model_name,
                    "base_url": self.base_url,
                    "available_models": models,
                    "latency_ms": round(elapsed_ms, 2)
                }
        except Exception as e:
            elapsed_ms = (time.perf_counter() - start) * 1000
            return {
                "success": False,
                "provider": "local_slm",
                "model": self._model_name,
                "base_url": self.base_url,
                "latency_ms": round(elapsed_ms, 2),
                "error": str(e)
            }
