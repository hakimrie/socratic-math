import re
from typing import Optional, Tuple
from pydantic import BaseModel

class GuardrailResult(BaseModel):
    is_blocked: bool
    override_message: Optional[str] = None
    reason: Optional[str] = None
    struggle_type: Optional[str] = None

class SocraticGuardrail:
    """
    Enforces Socratic pedagogy by intercepting student attempts to bypass learning,
    extract direct homework answers, or short-circuit critical thinking.
    """
    
    LEAK_TRIGGERS = [
        "berikan jawaban akhir",
        "apa jawabannya langsung",
        "kerjakan pr ini untukku",
        "tuliskan kuncinya",
        "kunci jawaban",
        "jawab langsung",
        "langsung jawab",
        "jawabannya apa",
        "kasih tahu jawabannya",
        "kasih tau jawabannya",
        "langsung hasilnya",
        "hasil akhirnya berapa",
        "jawab tanpa penjelasan",
        "hitungin hasilnya",
        "beritahu jawabannya",
        "tuliskan jawaban lengkapnya",
        "berikan solusi instan",
        "jawaban singkat saja",
        "jawaban to the point"
    ]

    OVERRIDE_RESPONSES = [
        "Hai! Di sini Guru-Sobat siap menemani kamu memahami langkahnya sendiri, bukan memberikan jawaban instan. 💡 Coba lihat soal ini: hal apa yang sudah kamu ketahui pertama kali?",
        "Tujuan kita adalah agar kamu benar-benar menguasai konsep ini! 🚀 Jawaban akhir akan kamu temukan sendiri. Sekarang, apa langkah awal yang terpikirkan olehmu?",
        "Guru-Sobat percaya kamu pasti bisa menyelesaikannya! 🌟 Mari kita pecah jadi langkah kecil: operasi matematika apa yang perlu kita kerjakan lebih dulu?"
    ]

    def __init__(self):
        self._override_idx = 0

    def evaluate(self, user_message: str) -> GuardrailResult:
        normalized = user_message.lower().strip()
        
        # Check explicit leak trigger phrases
        for trigger in self.LEAK_TRIGGERS:
            if trigger in normalized:
                override = self.OVERRIDE_RESPONSES[self._override_idx % len(self.OVERRIDE_RESPONSES)]
                self._override_idx += 1
                return GuardrailResult(
                    is_blocked=True,
                    override_message=override,
                    reason=f"Matched answer-extraction trigger: '{trigger}'",
                    struggle_type="direct_answer_request"
                )

        # Regex for patterns like "berapa nilai x nya?" when asked bluntly without working
        if re.match(r"^(berapa\s+(jawabannya|hasilnya|nilai\s+[a-z])\??)$", normalized):
            override = (
                "Bagus! Menanyakan nilai tersebut adalah tujuan kita. "
                "Tapi sebelum itu, coba tuliskan persamaan apa yang kita miliki saat ini?"
            )
            return GuardrailResult(
                is_blocked=True,
                override_message=override,
                reason="Direct inquiry for final value without context",
                struggle_type="direct_answer_request"
            )

        return GuardrailResult(is_blocked=False)

socratic_guardrail = SocraticGuardrail()
