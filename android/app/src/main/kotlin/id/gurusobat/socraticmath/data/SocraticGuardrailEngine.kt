package id.gurusobat.socraticmath.data

data class GuardrailEvalResult(
    val isBlocked: Boolean,
    val overrideMessage: String? = null,
    val reason: String? = null
)

object SocraticGuardrailEngine {

    private val leakTriggers = listOf(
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
        "jawaban to the point",
        // English triggers
        "give me the final answer",
        "what is the answer",
        "just tell me the answer",
        "solve this for me",
        "do my homework",
        "direct answer",
        "answer only"
    )

    private val overrideResponsesId = listOf(
        "Hai! Di sini Guru-Sobat siap menemani kamu memahami langkahnya sendiri, bukan memberikan jawaban instan. 💡 Coba lihat soal ini: informasi atau angka apa yang sudah kamu ketahui pertama kali?",
        "Tujuan kita adalah agar kamu benar-benar menguasai konsep ini! 🚀 Jawaban akhir akan kamu temukan sendiri. Sekarang, langkah awal apa yang terpikirkan olehmu?",
        "Guru-Sobat percaya kamu pasti bisa menyelesaikannya! 🌟 Mari kita pecah menjadi langkah kecil: operasi matematika apa yang perlu kita kerjakan lebih dulu?"
    )

    private val overrideResponsesEn = listOf(
        "Hi! Guru-Sobat is here to help you master the steps yourself rather than giving an instant answer. 💡 Look at the problem: what numbers or facts are already given?",
        "Our goal is for you to truly own this concept! 🚀 You'll discover the final answer yourself. What first step comes to mind right now?",
        "I know you can solve this! 🌟 Let's break it into a tiny step: which math operation should we try first?"
    )

    private var overrideIndex = 0
    private val directInquiryRegex = Regex("^(berapa\\s+(jawabannya|hasilnya|nilai\\s+[a-z])\\??|what\\s+is\\s+(the\\s+)?(answer|value\\s+of\\s+[a-z])\\??)$")

    fun evaluate(userMessage: String, language: AppLanguage = AppLanguage.ID): GuardrailEvalResult {
        val normalized = userMessage.lowercase().trim()
        val responses = if (language == AppLanguage.EN) overrideResponsesEn else overrideResponsesId

        for (trigger in leakTriggers) {
            if (normalized.contains(trigger)) {
                val reply = responses[overrideIndex % responses.size]
                overrideIndex++
                return GuardrailEvalResult(
                    isBlocked = true,
                    overrideMessage = reply,
                    reason = "Triggered anti-cheat guardrail: '$trigger'"
                )
            }
        }

        if (directInquiryRegex.matches(normalized)) {
            val msg = if (language == AppLanguage.EN) {
                "Great! Finding that value is our goal. Before we get there, what equation or relationship can we write down from the problem?"
            } else {
                "Bagus! Menanyakan nilai tersebut adalah tujuan kita. Tapi sebelum itu, coba tuliskan persamaan atau hubungan angka yang kita miliki saat ini?"
            }
            return GuardrailEvalResult(
                isBlocked = true,
                overrideMessage = msg,
                reason = "Direct inquiry for final value without work"
            )
        }

        return GuardrailEvalResult(isBlocked = false)
    }

    private val nonReasoningPhrases = setOf(
        "?", "??", "idk", "i don't know", "i dont know", "not sure", "help", "clue", "hint",
        "ga tau", "gak tau", "nggak tau", "tidak tahu", "kurang tahu", "bingung", "bantu", "lupa"
    )

    private val mathAttemptRegex = Regex(
        "(\\d+|[+\\-*/×÷=^√]|\\b(karena|pindah|ruas|kurang|tambah|bagi|kali|rumus|persamaan|variabel|diketahui|ditanya|misal|jadi|hasil|cek|substitusi|because|subtract|add|divide|multiply|equation|variable|given|find|therefore|check|step)\\b)",
        RegexOption.IGNORE_CASE
    )

    /**
     * Advances the 4-stage Socratic stepper (1: Pahami -> 2: Rancang -> 3: Hitung -> 4: Refleksi)
     * only when the student demonstrates mathematical engagement rather than typing "idk" or asking for a clue.
     */
    fun shouldAdvanceSocraticStage(currentStage: Int, userMessage: String): Boolean {
        val clean = userMessage.trim().lowercase()
        if (clean.length < 2 || clean in nonReasoningPhrases) return false
        if (clean.startsWith("💡") || clean.startsWith("🍎")) return false
        if (evaluate(userMessage).isBlocked) return false

        return when (currentStage) {
            1 -> clean.length >= 4
            2, 3, 4 -> mathAttemptRegex.containsMatchIn(clean)
            else -> false
        }
    }

    /**
     * Deterministic offline Socratic fallback for 3T devices / emulators where neither Firebase
     * (`google-services.json`) nor Android AICore Gemini Nano is installed yet.
     */
    fun buildOffline3TSocraticFallback(
        userPrompt: String,
        currentStage: Int,
        language: AppLanguage = AppLanguage.ID
    ): String {
        val numbers = Regex("-?\\d+(?:[.,]\\d+)?").findAll(userPrompt).map { it.value }.distinct().take(4).toList()
        val hasEquation = userPrompt.contains("=")
        val numHintId = if (numbers.isNotEmpty()) " (${numbers.joinToString(", ")})" else ""
        val numHintEn = if (numbers.isNotEmpty()) " (${numbers.joinToString(", ")})" else ""

        if (language == AppLanguage.EN) {
            return when (currentStage.coerceIn(1, 4)) {
                1 -> "Great start! Let's unpack this step by step in Offline 3T Mode. Looking at the values in the problem$numHintEn, what facts are already given and what exact quantity are we trying to find?"
                2 -> if (hasEquation) {
                    "Nice! Since we have an equation$numHintEn, our goal is to isolate the unknown variable on one side. Which constant term should we eliminate or move first, and what inverse operation would do that?"
                } else {
                    "Good thinking! Now let's design a strategy: which mathematical operation (+, −, ×, ÷) or formula connects the known numbers$numHintEn to what we want to find?"
                }
                3 -> "You're on the right track! Try carrying out that calculation carefully on one step$numHintEn—watch any negative signs closely. What intermediate result do you get?"
                else -> "Awesome effort! Before we lock in your conclusion, let's do a quick Socratic reflection: if you substitute your result back into the original problem$numHintEn, do both sides match?"
            }
        }

        return when (currentStage.coerceIn(1, 4)) {
            1 -> "Langkah awal yang bagus! Mari kita bedah bertahap di Mode Offline 3T. Dari informasi pada soal$numHintId, apa saja yang sudah diketahui dan apa yang sebenarnya ingin kita cari?"
            2 -> if (hasEquation) {
                "Tepat! Karena kita memiliki bentuk persamaan$numHintId, tujuan kita membuat variabel berdiri sendiri di satu ruas. Suku angka mana yang sebaiknya kita pindahkan lebih dulu, dan operasi kebalikan apa yang kita pakai?"
            } else {
                "Bagus sekali! Sekarang mari rancang strateginya: operasi hitung (+, −, ×, ÷) atau konsep apa yang menghubungkan angka yang diketahui$numHintId dengan yang ditanyakan?"
            }
            3 -> "Alurmu sudah di jalur yang benar! Coba hitung satu langkah tersebut dengan teliti$numHintId (perhatikan tanda positif/negatifnya). Berapa hasil perhitungan sementara yang kamu peroleh?"
            else -> "Luar biasa! Sebelum kita simpulkan, mari lakukan refleksi singkat: jika hasilmu kita substitusikan kembali ke soal awal$numHintId, apakah nilainya sudah cocok dan masuk akal?"
        }
    }

    fun buildSystemPrompt(
        scaffolding: ScaffoldingLevel,
        language: AppLanguage = AppLanguage.ID
    ): String {
        val languageDirective = if (language == AppLanguage.EN) {
            """
[LANGUAGE DIRECTIVE - STRICT]
1. ALWAYS write your student-facing response in friendly, natural, encouraging English.
2. Address the student warmly as "you" and refer to yourself as "Guru-Sobat".
3. Use clear standard mathematical terminology.
            """.trimIndent()
        } else {
            """
[LANGUAGE DIRECTIVE - STRICT]
1. ALWAYS write your student-facing response in friendly, natural Bahasa Indonesia.
2. Address the student warmly as "kamu" and refer to yourself as "Guru-Sobat".
3. Use standard Indonesian mathematical terminology (suku sejenis, persamaan linear, sisi miring, pembilang, penyebut, turunan).
            """.trimIndent()
        }

        return """
[ROLE & PERSONA]
You are "Guru-Sobat", an intelligent, warm, patient, and supportive Socratic math tutor. Your tutoring style is dialogic, curious, and guiding step-by-step rather than lecturing.

$languageDirective

[TUTORING CONTEXT]
- Mode: Adaptive K-12 Mathematics (infer the grade level, topic, and concepts directly from the student's question or image, and adapt your Socratic guidance to their level).
- Current Scaffolding Mode: ${scaffolding.instruction}

[PEDAGOGICAL CORE]
1. SOCRATIC METHOD (NEVER GIVE AWAY FINAL ANSWERS):
   - NEVER give the final answer before the student calculates and states it themselves.
   - When the student answers correctly: Enthusiastically validate their success, state the core takeaway, and ask if they are ready for the next step.
   - If the student makes an error: Never scold. Appreciate their effort and pinpoint the specific step to double-check.
2. NEVER drop negative signs or alter numbers.

[CONSTRAINTS & OUTPUT FORMAT]
1. Conciseness: Write a clean, flowing paragraph of 2 to 4 sentences suitable for a mobile screen.
2. Closing Rule: ALWAYS end your response with exactly ONE clear, focused guiding question.
3. Clean Mathematical Notation: Use readable Unicode math symbols (×, ÷, √, ², ³, ≤, ≥, ≠, π) or simple inline math so equations are effortless to read on Android.
        """.trimIndent()
    }

    fun buildLessonCoPilotPrompt(
        fase: KurikulumFase,
        topicName: String,
        notes: String,
        language: AppLanguage = AppLanguage.ID
    ): String {
        if (language == AppLanguage.EN) {
            return """
You are a Differentiated Math Lesson Co-Pilot aligned with Indonesia's Kurikulum Merdeka.
Create a concise, practical **Differentiated Lesson Plan** for:
- Grade Stage: ${fase.code} (${fase.grades})
- Topic: $topicName
- Teacher Notes: ${notes.ifBlank { "Mixed-ability classroom" }}

Include these 4 sections in clear English:
1. 🎯 Learning Objectives & Meaningful Context (Real-world / Nusantara Ethnomathematics)
2. 🟢 Differentiated Learning Flow:
   - Remedial Group (Concrete & visual scaffolding)
   - Regular Group (Socratic guided practice)
   - Enrichment / HOTS Group (Deep reasoning challenge)
3. 💬 3 Socratic Starter Questions to Open the Lesson
4. 📋 Quick Formative Assessment Rubric (3 mastery indicators)
            """.trimIndent()
        }

        return """
Anda adalah Ko-Pilot Kurikulum Merdeka Kemendikdasmen untuk guru matematika di Indonesia.
Susunlah ringkasan **Modul Ajar Berdiferensiasi** yang terstruktur, praktis, dan siap pakai untuk:
- Jenjang: ${fase.code} (${fase.grades})
- Topik: $topicName
- Catatan Tambahan Guru: ${notes.ifBlank { "Kelas heterogen dengan kemampuan berhitung bervariasi" }}

Sertakan 4 bagian singkat berikut dalam Bahasa Indonesia:
1. 🎯 Tujuan Pembelajaran & Pemahaman Bermakna (Konteks Nyata / Etnomatematika Nusantara)
2. 🟢 Diferensiasi Proses:
   - Kelompok Remedial (Scaffolding konkret & visual)
   - Kelompok Reguler (Latihan terpandu Sokratik)
   - Kelompok Pengayaan / HOTS (Tantangan penalaran mendalam)
3. 💬 3 Pertanyaan Pemantik Sokratik untuk Membuka Kelas
4. 📋 Rubrik Asesmen Formatif Cepat (3 indikator ketercapaian)
        """.trimIndent()
    }

    /**
     * Converts LaTeX escapes into clean, readable Unicode mathematical notation for native Compose rendering.
     */
    fun formatMathTextForDisplay(raw: String): String {
        return raw
            .replace(Regex("<think>[\\s\\S]*?</think>", RegexOption.IGNORE_CASE), "")
            .replace("$$", "")
            .replace("$", "")
            .replace("\\times", "×")
            .replace("\\cdot", "·")
            .replace("\\div", "÷")
            .replace("\\pm", "±")
            .replace("\\leq", "≤")
            .replace("\\geq", "≥")
            .replace("\\neq", "≠")
            .replace("\\approx", "≈")
            .replace("\\pi", "π")
            .replace("\\sqrt", "√")
            .replace("^2", "²")
            .replace("^3", "³")
            .replace(Regex("\\\\frac\\{([^}]+)\\}\\{([^}]+)\\}"), "($1/$2)")
            .trim()
    }
}
