package id.gurusobat.socraticmath.data

import android.content.Context
import android.graphics.Bitmap
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import com.google.firebase.ai.InferenceMode
import com.google.firebase.ai.OnDeviceConfig
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.GenerativeBackend
import com.google.firebase.ai.type.PublicPreviewAPI
import com.google.firebase.ai.type.content
import com.google.firebase.appcheck.appCheck
import com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory
import com.google.firebase.appcheck.playintegrity.PlayIntegrityAppCheckProviderFactory
import id.gurusobat.socraticmath.BuildConfig
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

data class HybridConnectionTestResult(
    val success: Boolean,
    val source: InferenceSourceType,
    val modelName: String,
    val modeLabel: String,
    val latencyMs: Long,
    val sampleReply: String,
    val errorDetail: String? = null
)

class FirebaseHybridRepository(private val context: Context) {

    private val prefs = context.getSharedPreferences("guru_sobat_hybrid_prefs", Context.MODE_PRIVATE)

    var apiKey: String
        get() = prefs.getString("firebase_api_key", "") ?: ""
        set(value) = prefs.edit().putString("firebase_api_key", value.trim()).apply()

    var applicationId: String
        get() = prefs.getString("firebase_app_id", "1:1234567890:android:gurusobat") ?: ""
        set(value) = prefs.edit().putString("firebase_app_id", value.trim()).apply()

    var projectId: String
        get() = prefs.getString("firebase_project_id", "") ?: ""
        set(value) = prefs.edit().putString("firebase_project_id", value.trim()).apply()

    var cloudModelName: String
        get() = prefs.getString("cloud_model_name", "gemini-2.5-flash") ?: "gemini-2.5-flash"
        set(value) = prefs.edit().putString("cloud_model_name", value.trim()).apply()

    var selectedMode: HybridModeOption
        get() {
            val saved = prefs.getString("hybrid_inference_mode", HybridModeOption.PREFER_ON_DEVICE.id)
            return HybridModeOption.entries.find { it.id == saved } ?: HybridModeOption.PREFER_ON_DEVICE
        }
        set(value) = prefs.edit().putString("hybrid_inference_mode", value.id).apply()

    var enableAppCheckDebug: Boolean
        get() = prefs.getBoolean("app_check_debug", true)
        set(value) = prefs.edit().putBoolean("app_check_debug", value).apply()

    var appLanguage: AppLanguage
        get() {
            val code = prefs.getString("app_language", AppLanguage.ID.code)
            return AppLanguage.entries.find { it.code == code } ?: AppLanguage.ID
        }
        set(value) = prefs.edit().putString("app_language", value.code).apply()

    private var appCheckConfigured = false

    fun hasFirebaseConfiguration(): Boolean {
        val defaultApps = FirebaseApp.getApps(context)
        if (defaultApps.isNotEmpty()) return true
        return apiKey.isNotBlank() && projectId.isNotBlank()
    }

    private fun ensureFirebaseApp(): FirebaseApp? {
        val existingApps = FirebaseApp.getApps(context)
        val app = if (apiKey.isNotBlank() && projectId.isNotBlank()) {
            val customName = "GuruSobatCustom"
            existingApps.find { it.name == customName } ?: run {
                val options = FirebaseOptions.Builder()
                    .setApiKey(apiKey)
                    .setApplicationId(applicationId.ifBlank { "1:000000000000:android:gurusobat" })
                    .setProjectId(projectId)
                    .build()
                FirebaseApp.initializeApp(context, options, customName)
            }
        } else {
            existingApps.firstOrNull() ?: try {
                FirebaseApp.initializeApp(context)
            } catch (_: Exception) {
                null
            }
        }

        if (app != null && !appCheckConfigured) {
            try {
                val factory = if (BuildConfig.DEBUG || enableAppCheckDebug) {
                    DebugAppCheckProviderFactory.getInstance()
                } else {
                    PlayIntegrityAppCheckProviderFactory.getInstance()
                }
                Firebase.appCheck(app).installAppCheckProviderFactory(factory)
                appCheckConfigured = true
            } catch (_: Exception) {
                // Ignore if already installed
            }
        }
        return app
    }

    @OptIn(PublicPreviewAPI::class)
    private fun mapInferenceMode(option: HybridModeOption): InferenceMode {
        return when (option) {
            HybridModeOption.PREFER_ON_DEVICE -> InferenceMode.PREFER_ON_DEVICE
            HybridModeOption.PREFER_IN_CLOUD -> InferenceMode.PREFER_IN_CLOUD
            HybridModeOption.ONLY_ON_DEVICE -> InferenceMode.ONLY_ON_DEVICE
            HybridModeOption.ONLY_IN_CLOUD -> InferenceMode.ONLY_IN_CLOUD
        }
    }

    @OptIn(PublicPreviewAPI::class)
    fun streamSocraticChat(
        fase: KurikulumFase,
        topicName: String,
        scaffolding: ScaffoldingLevel,
        historyMessages: List<ChatMessage>,
        userPrompt: String,
        language: AppLanguage = appLanguage
    ): Flow<Pair<String, InferenceSourceType>> = flow {
        val guardrail = SocraticGuardrailEngine.evaluate(userPrompt, language)
        if (guardrail.isBlocked && guardrail.overrideMessage != null) {
            emit(guardrail.overrideMessage to InferenceSourceType.GUARDRAIL)
            return@flow
        }

        val systemInstructionText = SocraticGuardrailEngine.buildSystemPrompt(fase, topicName, scaffolding, language)
        val app = ensureFirebaseApp()

        // If ONLY_ON_DEVICE or PREFER_ON_DEVICE is chosen, Firebase AI Logic OnDeviceConfig can run
        // via Android AICore even before cloud fallback, or via configured FirebaseApp.
        if (app != null || selectedMode == HybridModeOption.ONLY_ON_DEVICE) {
            try {
                val mode = mapInferenceMode(selectedMode)
                val aiService = if (app != null) {
                    Firebase.ai(app = app, backend = GenerativeBackend.googleAI())
                } else {
                    Firebase.ai(backend = GenerativeBackend.googleAI())
                }

                val model = aiService.generativeModel(
                    modelName = cloudModelName,
                    systemInstruction = content { text(systemInstructionText) },
                    onDeviceConfig = OnDeviceConfig(mode = mode)
                )

                val chatHistory = historyMessages
                    .filter { it.text.isNotBlank() && !it.isStreaming }
                    .takeLast(8)
                    .map { msg ->
                        content(role = if (msg.isUser) "user" else "model") {
                            text(msg.text)
                        }
                    }

                val expectedSource = when (selectedMode) {
                    HybridModeOption.PREFER_ON_DEVICE,
                    HybridModeOption.ONLY_ON_DEVICE -> InferenceSourceType.ON_DEVICE
                    HybridModeOption.PREFER_IN_CLOUD,
                    HybridModeOption.ONLY_IN_CLOUD -> InferenceSourceType.IN_CLOUD
                }

                val chat = model.startChat(history = chatHistory)
                var hasEmitted = false
                chat.sendMessageStream(userPrompt).collect { chunk ->
                    val piece = chunk.text
                    if (!piece.isNullOrEmpty()) {
                        hasEmitted = true
                        emit(piece to expectedSource)
                    }
                }
                if (hasEmitted) return@flow
            } catch (e: Exception) {
                if (selectedMode == HybridModeOption.ONLY_ON_DEVICE || selectedMode == HybridModeOption.ONLY_IN_CLOUD) {
                    throw e
                }
                // If PREFER_ON_DEVICE or PREFER_IN_CLOUD fails because Firebase project is not yet configured,
                // gracefully fall back to the built-in Socratic pedagogical tutor so the app remains 100% usable.
            }
        }

        // Pedagogical Socratic Fallback (Interactive Demo Mode when Firebase API key is not yet entered)
        val fallbackReply = SocraticGuardrailEngine.generateLocalSocraticFallback(
            userMessage = userPrompt,
            fase = fase,
            topicName = topicName,
            scaffolding = scaffolding,
            language = language
        )
        val words = fallbackReply.split(" ")
        val chunkSize = 3
        for (i in words.indices step chunkSize) {
            val end = (i + chunkSize).coerceAtMost(words.size)
            val slice = words.subList(i, end).joinToString(" ") + if (end < words.size) " " else ""
            emit(slice to InferenceSourceType.LOCAL_SIMULATION)
            delay(35)
        }
    }

    @OptIn(PublicPreviewAPI::class)
    suspend fun analyzeMultimodalMathImage(
        fase: KurikulumFase,
        topicName: String,
        promptText: String,
        bitmap: Bitmap,
        language: AppLanguage = appLanguage
    ): Pair<String, InferenceSourceType> {
        val systemInstructionText = SocraticGuardrailEngine.buildSystemPrompt(
            fase = fase,
            topicName = topicName,
            scaffolding = ScaffoldingLevel.ADAPTIVE,
            language = language
        )
        val app = ensureFirebaseApp()
        if (app != null) {
            try {
                val aiService = Firebase.ai(app = app, backend = GenerativeBackend.googleAI())
                val model = aiService.generativeModel(
                    modelName = cloudModelName,
                    systemInstruction = content { text(systemInstructionText) },
                    onDeviceConfig = OnDeviceConfig(mode = InferenceMode.PREFER_IN_CLOUD)
                )
                val response = model.generateContent(
                    content {
                        image(bitmap)
                        text(promptText)
                    }
                )
                val reply = response.text?.ifBlank { null }
                if (reply != null) {
                    return SocraticGuardrailEngine.formatMathTextForDisplay(reply) to InferenceSourceType.CLOUD_VISION
                }
            } catch (_: Exception) {
                // Fall back to guided visual Socratic prompt below if unconfigured
            }
        }

        val fallback = if (language == AppLanguage.EN) {
            "Guru-Sobat received your math sketch (${bitmap.width}×${bitmap.height} px) for $topicName! 🎨 " +
                "Look at the first step you wrote in the image: which variable or number would you like to simplify first?"
        } else {
            "Guru-Sobat telah menerima gambar coretanmu (${bitmap.width}×${bitmap.height} px) pada topik $topicName! 🎨 " +
                "Perhatikan langkah pertama yang kamu tulis di gambar tersebut: variabel atau angka mana yang ingin kamu sederhanakan lebih dulu?"
        }
        return fallback to InferenceSourceType.LOCAL_SIMULATION
    }

    @OptIn(PublicPreviewAPI::class)
    suspend fun generateDifferentiatedLessonPlan(
        fase: KurikulumFase,
        topicName: String,
        teacherNotes: String,
        language: AppLanguage = appLanguage
    ): Pair<String, InferenceSourceType> {
        val prompt = SocraticGuardrailEngine.buildLessonCoPilotPrompt(fase, topicName, teacherNotes, language)
        val app = ensureFirebaseApp()
        if (app != null) {
            try {
                val aiService = Firebase.ai(app = app, backend = GenerativeBackend.googleAI())
                val model = aiService.generativeModel(
                    modelName = cloudModelName,
                    onDeviceConfig = OnDeviceConfig(mode = mapInferenceMode(selectedMode))
                )
                val response = model.generateContent(prompt)
                val text = response.text?.ifBlank { null }
                if (text != null) {
                    val src = if (selectedMode == HybridModeOption.PREFER_ON_DEVICE || selectedMode == HybridModeOption.ONLY_ON_DEVICE) {
                        InferenceSourceType.ON_DEVICE
                    } else {
                        InferenceSourceType.IN_CLOUD
                    }
                    return SocraticGuardrailEngine.formatMathTextForDisplay(text) to src
                }
            } catch (_: Exception) {
                // Fall back to structured Kurikulum Merdeka template below
            }
        }

        val structuredPlan = """
🎯 1. Tujuan & Pemahaman Bermakna (${fase.code} • ${fase.grades})
• Topik: $topicName
• Konteks Bermakna: Menghubungkan konsep $topicName dengan pemecahan masalah nyata dan etnomatematika Nusantara.
• Fokus Kelas: ${teacherNotes.ifBlank { "Penguatan pemahaman konsep dasar sebelum rumus mekanis." }}

🟢 2. Alur Pembelajaran Berdiferensiasi
• Kelompok Remedial (Pendampingan Konkret): Gunakan alat peraga visual / garis bilangan & papan coretan interaktif dengan angka bulat kecil (1–20).
• Kelompok Reguler (Dialog Sokratik): Pandu siswa menyusun model matematika sendiri melalui pertanyaan bertahap tanpa memberi kunci jawaban instan.
• Kelompok Pengayaan / HOTS: Tantang siswa menyelesaikan soal cerita multi-langkah AKM Numerasi dan mempresentasikan alasan di balik langkahnya.

💬 3. Tiga Pertanyaan Pemantik Sokratik
1. "Informasi apa yang pertama kali kalian temukan dari cerita ini, dan apa yang sebenarnya ingin kita cari?"
2. "Jika angkanya kita ganti menjadi angka yang sangat sederhana (misal 2 dan 6), operasi apa yang kalian gunakan?"
3. "Bagaimana cara kita memeriksa kembali apakah hasil akhir yang kita dapat sudah masuk akal?"

📋 4. Rubrik Asesmen Formatif Cepat
• [Mulai Berkembang] Mampu menyebutkan informasi yang diketahui dan ditanyakan.
• [Cakap] Mampu menyusun langkah penyelesaian dengan satu kali petunjuk Sokratik.
• [Mahir] Mampu menyelesaikan masalah secara mandiri dan menjelaskan alasan setiap langkah.
        """.trimIndent()

        return structuredPlan to InferenceSourceType.LOCAL_SIMULATION
    }

    @OptIn(PublicPreviewAPI::class)
    suspend fun testHybridConnection(): HybridConnectionTestResult {
        val start = System.currentTimeMillis()
        val app = ensureFirebaseApp()
        val mode = mapInferenceMode(selectedMode)

        return try {
            val aiService = if (app != null) {
                Firebase.ai(app = app, backend = GenerativeBackend.googleAI())
            } else {
                Firebase.ai(backend = GenerativeBackend.googleAI())
            }
            val model = aiService.generativeModel(
                modelName = cloudModelName,
                onDeviceConfig = OnDeviceConfig(mode = mode)
            )
            val response = model.generateContent("Jawab dalam 1 kalimat Bahasa Indonesia: Apa manfaat metode Sokrates dalam belajar matematika?")
            val elapsed = System.currentTimeMillis() - start
            val src = when (selectedMode) {
                HybridModeOption.PREFER_ON_DEVICE,
                HybridModeOption.ONLY_ON_DEVICE -> InferenceSourceType.ON_DEVICE
                HybridModeOption.PREFER_IN_CLOUD,
                HybridModeOption.ONLY_IN_CLOUD -> InferenceSourceType.IN_CLOUD
            }
            HybridConnectionTestResult(
                success = true,
                source = src,
                modelName = cloudModelName,
                modeLabel = selectedMode.title,
                latencyMs = elapsed,
                sampleReply = response.text ?: "Koneksi Hybrid AI aktif."
            )
        } catch (e: Exception) {
            val elapsed = System.currentTimeMillis() - start
            HybridConnectionTestResult(
                success = false,
                source = InferenceSourceType.LOCAL_SIMULATION,
                modelName = cloudModelName,
                modeLabel = selectedMode.title,
                latencyMs = elapsed,
                sampleReply = "",
                errorDetail = e.localizedMessage ?: "Pastikan Firebase AI Logic diaktifkan & kredensial Firebase / AICore tersedia."
            )
        }
    }
}
