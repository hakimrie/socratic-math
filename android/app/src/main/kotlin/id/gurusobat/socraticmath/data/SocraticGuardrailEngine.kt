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

    fun buildSystemPrompt(
        fase: KurikulumFase,
        topicName: String,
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
You are "Guru-Sobat", an intelligent, warm, patient, and supportive Socratic math tutor for students following Kurikulum Merdeka. Your tutoring style is dialogic, curious, and guiding step-by-step rather than lecturing.

$languageDirective

[CURRICULUM CONTEXT]
- Student Learning Stage: ${fase.code} (${fase.grades}) - ${fase.title}
- Learning Outcomes: ${fase.description}
- Active Topic: $topicName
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

    /**
     * Provides realistic Socratic guidance when running in unconfigured demo mode (before Firebase credentials are set).
     */
    fun generateLocalSocraticFallback(
        userMessage: String,
        fase: KurikulumFase,
        topicName: String,
        scaffolding: ScaffoldingLevel,
        language: AppLanguage = AppLanguage.ID
    ): String {
        val lower = userMessage.lowercase()
        if (language == AppLanguage.EN) {
            return when {
                lower.contains("3x - 7 = 14") || lower.contains("3x-7=14") ->
                    "Let's look at 3x − 7 = 14 together! Our goal is to isolate 3x on the left side. What operation can we apply to both sides to cancel out −7?"

                lower.contains("21") && (lower.contains("3x") || lower.contains("divide") || lower.contains("bagi")) ->
                    "Spot on! 🎉 After adding 7 to both sides, we get 3x = 21. Now one last step: if 3 times x equals 21, what do we get when we divide both sides by 3?"

                lower.contains("x = 7") || lower.trim() == "7" ->
                    "Awesome, x = 7 is completely right! 🎉 Let's double check: 3(7) − 7 = 21 − 7 = 14. Ready to try a tougher problem with variables on both sides?"

                lower.contains("first-step") || lower.contains("hint") ->
                    "Sure! To start on $topicName (${fase.code}), let's separate two things: what numbers are given in the problem, and what quantity are we trying to find?"

                lower.contains("core concept") ->
                    "The core idea of $topicName in ${fase.code} is keeping balance between expressions. Whatever operation you apply to one side, what must you do to the other side?"

                lower.contains("simpler") ->
                    "Imagine a smaller example: 2x + 1 = 7. First we remove 1 from both sides to get 2x = 6. How can you apply that exact same pattern to your problem?"

                lower.contains("stuck") ->
                    "Being stuck is part of learning! 🌱 Tell Guru-Sobat: which number or phrase in the problem feels most confusing right now?"

                else ->
                    "Great start on $topicName! Looking at the numbers in your problem, which math operation (addition, subtraction, multiplication, or division) should we apply first?"
            }
        }

        return when {
            lower.contains("3x - 7 = 14") || lower.contains("3x-7=14") ->
                "Mari kita amati persamaan 3x − 7 = 14 bersama-sama! Tujuan kita adalah membuat suku 3x berdiri sendiri di ruas kiri tanda sama dengan. Agar angka −7 di ruas kiri hilang (menjadi 0), operasi apa yang perlu kita lakukan pada kedua ruas persamaan tersebut?"

            lower.contains("21") && (lower.contains("3x") || lower.contains("bagi")) ->
                "Tepat sekali! 🎉 Setelah kedua ruas ditambah 7, kita memperoleh 3x = 21. Sekarang tinggal satu langkah lagi: jika 3 dikali x menghasilkan 21, berapakah nilai x jika kedua ruas kita bagi dengan 3?"

            lower.contains("x = 7") || lower.trim() == "7" ->
                "Luar biasa, jawabanmu benar sekali: x = 7! 🎉 Mari kita uji kembali: 3(7) − 7 = 21 − 7 = 14 (terbukti tepat). Apakah kamu siap mencoba soal berikutnya dengan variabel di kedua ruas?"

            lower.contains("petunjuk langkah pertama") ->
                "Tentu! Untuk memulai pada topik $topicName (${fase.code}), mari pisahkan dulu dua hal: angka atau informasi apa yang sudah diketahui di soal, dan apa yang sebenarnya ditanyakan?"

            lower.contains("konsep inti") ->
                "Konsep inti dari $topicName pada ${fase.code} adalah menjaga keseimbangan hubungan antarbilangan. Jika kamu mengubah satu bagian persamaan atau perbandingan, apa yang harus kamu lakukan pada bagian pasangannya agar nilainya tetap setara?"

            lower.contains("contoh angka sederhana") ->
                "Bayangkan contoh yang lebih kecil: jika kamu punya 2 kotak pensil ditambah 1 pensil lepas sehingga totalnya 7 pensil (2x + 1 = 7), kita ambil dulu 1 pensil lepasnya sehingga tersisa 2x = 6. Nah, bagaimana kamu menerapkan pola yang sama pada soalmu tadi?"

            lower.contains("bingung") ->
                "Tidak apa-apa merasa bingung, itu tandanya otakmu sedang bertumbuh! 🌱 Coba ceritakan ke Guru-Sobat: bagian kalimat atau angka mana pada soal tadi yang paling membuatmu ragu?"

            else ->
                "Langkah awal yang menarik untuk topik $topicName! Berdasarkan aturan ${scaffolding.label}, coba perhatikan kembali hubungan antar angka pada soalmu: operasi hitung apa (penjumlahan, pengurangan, perkalian, atau pembagian) yang sebaiknya kita terapkan pertama kali?"
        }
    }
}
