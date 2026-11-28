package id.gurusobat.socraticmath.data

import android.content.Context
import android.graphics.Bitmap
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import com.google.firebase.ai.InferenceMode
import com.google.firebase.ai.InferenceSource
import com.google.firebase.ai.OnDeviceConfig
import com.google.firebase.ai.OnDeviceModelStatus
import com.google.firebase.ai.ai
import com.google.firebase.ai.ondevice.FirebaseAIOnDevice
import com.google.firebase.ai.type.FirebaseAIOnDeviceNotAvailableException
import com.google.firebase.ai.type.GenerativeBackend
import com.google.firebase.ai.type.PublicPreviewAPI
import com.google.firebase.ai.type.content
import com.google.firebase.appcheck.appCheck
import com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory
import com.google.firebase.appcheck.playintegrity.PlayIntegrityAppCheckProviderFactory
import com.google.firebase.remoteconfig.remoteConfig
import com.google.firebase.remoteconfig.remoteConfigSettings
import id.gurusobat.socraticmath.BuildConfig
import id.gurusobat.socraticmath.R
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.tasks.await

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
        get() {
            val saved = prefs.getString("cloud_model_name", "gemini-3.8-flash") ?: "gemini-3.8-flash"
            return when (saved) {
                "gemini-2.5-flash" -> "gemini-3.8-flash"
                "gemini-2.5-flash-lite" -> "gemini-3.5-flash-lite"
                else -> saved
            }
        }
        set(value) = prefs.edit()
            .putString("cloud_model_name", value.trim())
            .putBoolean("user_overrode_cloud_model", true)
            .apply()

    var selectedMode: HybridModeOption
        get() {
            val saved = prefs.getString("hybrid_inference_mode", HybridModeOption.PREFER_ON_DEVICE.id)
            return HybridModeOption.entries.find { it.id == saved } ?: HybridModeOption.PREFER_ON_DEVICE
        }
        set(value) = prefs.edit()
            .putString("hybrid_inference_mode", value.id)
            .putBoolean("user_overrode_hybrid_mode", true)
            .apply()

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

    @Volatile
    var isRemoteConfigSynced: Boolean = false
        private set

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

    /**
     * Fetches and activates Firebase Remote Config (`cloud_model_name`, `default_inference_mode`)
     * so hybrid routing policies and cloud fallback model versions can be updated without an app release.
     */
    suspend fun syncRemoteConfig(): Boolean {
        val app = ensureFirebaseApp() ?: return false
        return try {
            val rc = Firebase.remoteConfig(app)
            val settings = remoteConfigSettings {
                minimumFetchIntervalInSeconds = if (BuildConfig.DEBUG) 60L else 3600L
            }
            rc.setConfigSettingsAsync(settings).await()
            rc.setDefaultsAsync(R.xml.remote_config_defaults).await()
            rc.fetchAndActivate().await()

            val remoteModel = rc.getString("cloud_model_name").trim()
            if (remoteModel.isNotBlank() && !prefs.getBoolean("user_overrode_cloud_model", false)) {
                prefs.edit().putString("cloud_model_name", remoteModel).apply()
            }

            val remoteMode = rc.getString("default_inference_mode").trim()
            if (remoteMode.isNotBlank() && !prefs.getBoolean("user_overrode_hybrid_mode", false)) {
                val matched = HybridModeOption.entries.find { it.id.equals(remoteMode, ignoreCase = true) }
                if (matched != null) {
                    prefs.edit().putString("hybrid_inference_mode", matched.id).apply()
                }
            }

            isRemoteConfigSynced = true
            true
        } catch (_: Exception) {
            false
        }
    }

    /**
     * Queries Android AICore via `GenerativeModel.onDeviceExtension.checkStatus()` (falling back to
     * `FirebaseAIOnDevice` when unconfigured) to report real Gemini Nano readiness.
     */
    @OptIn(PublicPreviewAPI::class)
    @Suppress("DEPRECATION")
    suspend fun checkOnDeviceNanoStatus(): String {
        return try {
            val app = ensureFirebaseApp()
            if (app != null) {
                val aiService = Firebase.ai(app = app, backend = GenerativeBackend.googleAI())
                val probeModel = aiService.generativeModel(
                    modelName = cloudModelName,
                    onDeviceConfig = OnDeviceConfig(mode = InferenceMode.PREFER_ON_DEVICE)
                )
                return when (probeModel.onDeviceExtension?.checkStatus()) {
                    OnDeviceModelStatus.AVAILABLE -> "AVAILABLE"
                    OnDeviceModelStatus.DOWNLOADING -> "DOWNLOADING"
                    OnDeviceModelStatus.DOWNLOADABLE -> "DOWNLOADABLE"
                    OnDeviceModelStatus.UNAVAILABLE -> "UNAVAILABLE"
                    else -> "UNAVAILABLE"
                }
            }
            when (FirebaseAIOnDevice.checkStatus()) {
                com.google.firebase.ai.ondevice.OnDeviceModelStatus.AVAILABLE -> "AVAILABLE"
                com.google.firebase.ai.ondevice.OnDeviceModelStatus.DOWNLOADING -> "DOWNLOADING"
                com.google.firebase.ai.ondevice.OnDeviceModelStatus.DOWNLOADABLE -> "DOWNLOADABLE"
                else -> "UNAVAILABLE"
            }
        } catch (_: Throwable) {
            "UNAVAILABLE"
        }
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
    private fun mapSdkInferenceSource(
        sdkSource: InferenceSource?,
        fallbackOption: HybridModeOption
    ): InferenceSourceType {
        return when (sdkSource) {
            InferenceSource.ON_DEVICE -> InferenceSourceType.ON_DEVICE
            InferenceSource.IN_CLOUD -> InferenceSourceType.IN_CLOUD
            else -> when (fallbackOption) {
                HybridModeOption.ONLY_ON_DEVICE,
                HybridModeOption.PREFER_ON_DEVICE -> InferenceSourceType.ON_DEVICE
                HybridModeOption.PREFER_IN_CLOUD,
                HybridModeOption.ONLY_IN_CLOUD -> InferenceSourceType.IN_CLOUD
            }
        }
    }

    @OptIn(PublicPreviewAPI::class)
    fun streamSocraticChat(
        scaffolding: ScaffoldingLevel,
        historyMessages: List<ChatMessage>,
        userPrompt: String,
        language: AppLanguage = appLanguage,
        isOfflineGuest: Boolean = false,
        currentStage: Int = 1
    ): Flow<Pair<String, InferenceSourceType>> = flow {
        val guardrail = SocraticGuardrailEngine.evaluate(userPrompt, language)
        if (guardrail.isBlocked && guardrail.overrideMessage != null) {
            emit(guardrail.overrideMessage to InferenceSourceType.GUARDRAIL)
            return@flow
        }

        val effectiveModeOption = if (isOfflineGuest) {
            HybridModeOption.ONLY_ON_DEVICE
        } else {
            selectedMode
        }
        val app = ensureFirebaseApp()

        // Zero-Firebase Clone / Offline 3T Graceful Path when google-services.json is absent
        if (app == null) {
            val fallbackReply = SocraticGuardrailEngine.buildOffline3TSocraticFallback(
                userPrompt = userPrompt,
                currentStage = currentStage,
                language = language
            )
            val words = fallbackReply.split(" ")
            for (i in words.indices) {
                val piece = if (i == 0) words[i] else " ${words[i]}"
                emit(piece to InferenceSourceType.LOCAL_SIMULATION)
                delay(18L)
            }
            return@flow
        }

        val systemInstructionText = SocraticGuardrailEngine.buildSystemPrompt(scaffolding, language)
        var hasEmitted = false
        try {
            val mode = mapInferenceMode(effectiveModeOption)
            val aiService = Firebase.ai(app = app, backend = GenerativeBackend.googleAI())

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

            val chat = model.startChat(history = chatHistory)
            chat.sendMessageStream(userPrompt).collect { chunk ->
                val piece = chunk.text
                if (!piece.isNullOrEmpty()) {
                    hasEmitted = true
                    val actualSource = mapSdkInferenceSource(chunk.inferenceSource, effectiveModeOption)
                    emit(piece to actualSource)
                }
            }
            if (!hasEmitted) {
                throw IllegalStateException("Model tidak mengembalikan respons.")
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (hasEmitted) return@flow
            // In Offline 3T mode (or ONLY_ON_DEVICE on an emulator without AICore), degrade gracefully
            // to deterministic offline Socratic hints rather than breaking the student's learning flow.
            if (isOfflineGuest ||
                effectiveModeOption == HybridModeOption.ONLY_ON_DEVICE ||
                e is FirebaseAIOnDeviceNotAvailableException
            ) {
                val fallbackReply = SocraticGuardrailEngine.buildOffline3TSocraticFallback(
                    userPrompt = userPrompt,
                    currentStage = currentStage,
                    language = language
                )
                emit(fallbackReply to InferenceSourceType.LOCAL_SIMULATION)
                return@flow
            }
            throw e
        }
    }

    @OptIn(PublicPreviewAPI::class)
    suspend fun analyzeMultimodalMathImage(
        promptText: String,
        bitmap: Bitmap,
        language: AppLanguage = appLanguage
    ): Pair<String, InferenceSourceType> {
        val systemInstructionText = SocraticGuardrailEngine.buildSystemPrompt(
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
                    val src = if (response.inferenceSource == InferenceSource.ON_DEVICE) {
                        InferenceSourceType.ON_DEVICE
                    } else {
                        InferenceSourceType.CLOUD_VISION
                    }
                    return SocraticGuardrailEngine.formatMathTextForDisplay(reply) to src
                }
            } catch (_: Exception) {
                // Fall back to guided visual Socratic prompt below if unconfigured or offline
            }
        }

        val fallback = if (language == AppLanguage.EN) {
            "Guru-Sobat received your math sketch (${bitmap.width}×${bitmap.height} px)! 🎨 " +
                "Look at the first step you wrote in the image: which variable or number would you like to simplify first?"
        } else {
            "Guru-Sobat telah menerima gambar coretanmu (${bitmap.width}×${bitmap.height} px)! 🎨 " +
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
                    val src = mapSdkInferenceSource(response.inferenceSource, selectedMode)
                    return SocraticGuardrailEngine.formatMathTextForDisplay(text) to src
                }
            } catch (_: Exception) {
                // Fall back to structured Kurikulum Merdeka template below
            }
        }

        val structuredPlan = if (language == AppLanguage.EN) {
            """
🎯 1. Objectives & Meaningful Context (${fase.code} • ${fase.grades})
• Topic: $topicName
• Real-World Context: Connecting $topicName to everyday problem-solving and Nusantara ethnomathematics.
• Classroom Focus: ${teacherNotes.ifBlank { "Strengthening conceptual understanding before mechanical formulas." }}

🟢 2. Differentiated Learning Pathways
• Remedial Group (Concrete Support): Use visual number lines & the interactive Coretan scratchpad with small integers (1–20).
• Regular Group (Socratic Dialogue): Guide students to construct mathematical models through step-by-step questioning without leaking final answers.
• Enrichment / HOTS Group: Challenge students with multi-step AKM Numeracy problems and ask them to justify each algebraic transition.

💬 3. Three Socratic Starter Questions
1. "What facts do we notice first in this story, and what exact quantity are we trying to find?"
2. "If we replaced the numbers with tiny numbers like 2 and 6, which operation would make sense?"
3. "How can we verify on our own whether our final value actually satisfies the original problem?"

📋 4. Quick Formative Assessment Rubric
• [Emerging] Identifies given facts and the target unknown accurately.
• [Proficient] Formulates and solves steps with at most one Socratic nudge.
• [Mastery] Solves independently and articulates why each step holds.
            """.trimIndent()
        } else {
            """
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
        }

        return structuredPlan to InferenceSourceType.LOCAL_SIMULATION
    }

    @OptIn(PublicPreviewAPI::class)
    suspend fun testHybridConnection(): HybridConnectionTestResult {
        val start = System.currentTimeMillis()
        val app = ensureFirebaseApp()
        val mode = mapInferenceMode(selectedMode)

        if (app == null) {
            val elapsed = System.currentTimeMillis() - start
            val nanoState = checkOnDeviceNanoStatus()
            return HybridConnectionTestResult(
                success = false,
                source = InferenceSourceType.LOCAL_SIMULATION,
                modelName = cloudModelName,
                modeLabel = selectedMode.title,
                latencyMs = elapsed,
                sampleReply = "",
                errorDetail = "google-services.json belum terpasang (AICore Nano: $nanoState). Mode Simulasi Sokratik 3T aktif."
            )
        }

        return try {
            val aiService = Firebase.ai(app = app, backend = GenerativeBackend.googleAI())
            val model = aiService.generativeModel(
                modelName = cloudModelName,
                onDeviceConfig = OnDeviceConfig(mode = mode)
            )
            val prompt = if (appLanguage == AppLanguage.EN) {
                "Reply in 1 short sentence: Why does the Socratic method help students learn math?"
            } else {
                "Jawab dalam 1 kalimat Bahasa Indonesia: Apa manfaat metode Sokrates dalam belajar matematika?"
            }
            val response = model.generateContent(prompt)
            val elapsed = System.currentTimeMillis() - start
            val actualSrc = mapSdkInferenceSource(response.inferenceSource, selectedMode)
            HybridConnectionTestResult(
                success = true,
                source = actualSrc,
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
