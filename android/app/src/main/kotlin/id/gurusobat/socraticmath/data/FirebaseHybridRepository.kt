package id.gurusobat.socraticmath.data

import android.content.Context
import android.graphics.Bitmap
import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import com.google.firebase.ai.DownloadStatus
import com.google.firebase.ai.InferenceMode
import com.google.firebase.ai.InferenceSource
import com.google.firebase.ai.OnDeviceConfig
import com.google.firebase.ai.OnDeviceModelOption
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
import id.gurusobat.socraticmath.a2ui.A2uiCatalogSpec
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
        get() = prefs.getBoolean("app_check_debug", BuildConfig.USE_DEBUG_APP_CHECK)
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

    @OptIn(PublicPreviewAPI::class)
    @Volatile
    private var resolvedOnDeviceOption: OnDeviceModelOption? = null

    @Volatile
    private var lastKnownOnDeviceAvailable: Boolean = false

    companion object {
        private const val TAG = "GuruSobatHybrid"
    }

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
            val factory = if (BuildConfig.USE_DEBUG_APP_CHECK) {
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

    @OptIn(PublicPreviewAPI::class)
    private fun modelOptionDisplayName(option: OnDeviceModelOption): String {
        return when (option) {
            OnDeviceModelOption.PREVIEW_FAST -> "Nano 4 Fast"
            OnDeviceModelOption.PREVIEW -> "Nano 4"
            OnDeviceModelOption.STABLE -> "Nano Stable"
            else -> "Nano"
        }
    }

    /**
     * Probes AICore across all supported on-device Gemini Nano tiers in priority order:
     * 1. `PREVIEW_FAST` (Gemini Nano 4 Fast — Galaxy S26 Ultra / Snapdragon 8 Elite / Tensor G5+)
     * 2. `PREVIEW` (Gemini Nano 4 Preview / Full)
     * 3. `STABLE` (Gemini Nano v3 Stable)
     *
     * Without `modelOption`, `OnDeviceConfig` defaults to `STABLE`, which reports `DOWNLOADABLE`
     * even when Gemini Nano 4 Fast (`PREVIEW_FAST`) is already `AVAILABLE` in AICore.
     */
    @OptIn(PublicPreviewAPI::class)
    private suspend fun resolveBestOnDeviceModel(
        app: FirebaseApp
    ): Pair<OnDeviceModelOption, OnDeviceModelStatus> {
        val aiService = Firebase.ai(app = app, backend = GenerativeBackend.googleAI())
        val candidates = listOf(
            OnDeviceModelOption.PREVIEW_FAST,
            OnDeviceModelOption.PREVIEW,
            OnDeviceModelOption.STABLE
        )

        var bestFallbackOption = OnDeviceModelOption.PREVIEW_FAST
        var bestFallbackStatus = OnDeviceModelStatus.UNAVAILABLE

        for (option in candidates) {
            val status = try {
                val probe = aiService.generativeModel(
                    modelName = cloudModelName,
                    onDeviceConfig = OnDeviceConfig(
                        mode = InferenceMode.ONLY_ON_DEVICE,
                        modelOption = option
                    )
                )
                probe.onDeviceExtension?.checkStatus() ?: OnDeviceModelStatus.UNAVAILABLE
            } catch (t: Throwable) {
                Log.d(TAG, "Probe failed for $option: ${t.message}")
                OnDeviceModelStatus.UNAVAILABLE
            }

            if (status == OnDeviceModelStatus.AVAILABLE) {
                resolvedOnDeviceOption = option
                lastKnownOnDeviceAvailable = true
                Log.i(TAG, "Selected AVAILABLE AICore model tier: $option (${modelOptionDisplayName(option)})")
                return option to OnDeviceModelStatus.AVAILABLE
            }

            if (status == OnDeviceModelStatus.DOWNLOADING && bestFallbackStatus != OnDeviceModelStatus.DOWNLOADING) {
                bestFallbackOption = option
                bestFallbackStatus = status
            } else if (status == OnDeviceModelStatus.DOWNLOADABLE &&
                bestFallbackStatus == OnDeviceModelStatus.UNAVAILABLE
            ) {
                bestFallbackOption = option
                bestFallbackStatus = status
            }
        }

        resolvedOnDeviceOption = bestFallbackOption
        lastKnownOnDeviceAvailable = false
        return bestFallbackOption to bestFallbackStatus
    }

    @OptIn(PublicPreviewAPI::class)
    private suspend fun buildResolvedOnDeviceConfig(
        app: FirebaseApp,
        mode: InferenceMode
    ): OnDeviceConfig {
        if (mode == InferenceMode.ONLY_IN_CLOUD) {
            return OnDeviceConfig(mode = mode)
        }
        val option = if (lastKnownOnDeviceAvailable && resolvedOnDeviceOption != null) {
            resolvedOnDeviceOption!!
        } else {
            resolveBestOnDeviceModel(app).first
        }
        return OnDeviceConfig(
            mode = mode,
            modelOption = option
        )
    }

    /**
     * Queries Android AICore across `PREVIEW_FAST` (Gemini Nano 4 Fast), `PREVIEW`, and `STABLE`
     * to report accurate Gemini Nano readiness.
     */
    @OptIn(PublicPreviewAPI::class)
    @Suppress("DEPRECATION")
    suspend fun checkOnDeviceNanoStatus(): String {
        return try {
            val app = ensureFirebaseApp()
            if (app != null) {
                val (option, status) = resolveBestOnDeviceModel(app)
                val tierLabel = modelOptionDisplayName(option)
                return when (status) {
                    OnDeviceModelStatus.AVAILABLE -> "AVAILABLE ($tierLabel)"
                    OnDeviceModelStatus.DOWNLOADING -> "DOWNLOADING ($tierLabel)"
                    OnDeviceModelStatus.DOWNLOADABLE -> "DOWNLOADABLE ($tierLabel)"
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
        } catch (t: Throwable) {
            Log.w(TAG, "checkOnDeviceNanoStatus failed: ${t.message}")
            "UNAVAILABLE"
        }
    }

    /**
     * Triggers an explicit AICore model download for the resolved `OnDeviceModelOption` when
     * `checkOnDeviceNanoStatus()` reports `DOWNLOADABLE`.
     */
    @OptIn(PublicPreviewAPI::class)
    fun downloadOnDeviceNanoModel(): Flow<String> = flow {
        val app = ensureFirebaseApp()
        if (app == null) {
            emit("UNAVAILABLE")
            return@flow
        }
        val (option, currentStatus) = resolveBestOnDeviceModel(app)
        val tierLabel = modelOptionDisplayName(option)
        if (currentStatus == OnDeviceModelStatus.AVAILABLE) {
            emit("AVAILABLE ($tierLabel)")
            return@flow
        }
        val aiService = Firebase.ai(app = app, backend = GenerativeBackend.googleAI())
        val model = aiService.generativeModel(
            modelName = cloudModelName,
            onDeviceConfig = OnDeviceConfig(
                mode = InferenceMode.ONLY_ON_DEVICE,
                modelOption = option
            )
        )
        val ext = model.onDeviceExtension
        if (ext == null) {
            emit("UNAVAILABLE")
            return@flow
        }
        emit("DOWNLOADING ($tierLabel)")
        ext.download().collect { dlStatus ->
            when (dlStatus) {
                is DownloadStatus.DownloadStarted -> emit("DOWNLOADING ($tierLabel)")
                is DownloadStatus.DownloadInProgress -> {
                    val mb = dlStatus.totalBytesDownloaded / (1024 * 1024)
                    emit("DOWNLOADING (${mb}MB)")
                }
                is DownloadStatus.DownloadCompleted -> {
                    resolvedOnDeviceOption = option
                    lastKnownOnDeviceAvailable = true
                    emit("AVAILABLE ($tierLabel)")
                }
                is DownloadStatus.DownloadFailed -> {
                    Log.w(TAG, "AICore download failed: ${dlStatus.exception.message}", dlStatus.exception)
                    emit("DOWNLOADABLE ($tierLabel)")
                }
            }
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

        val baseSystemInstruction = SocraticGuardrailEngine.buildSystemPrompt(scaffolding, language)
        var hasEmitted = false
        try {
            val mode = mapInferenceMode(effectiveModeOption)
            val aiService = Firebase.ai(app = app, backend = GenerativeBackend.googleAI())
            val onDeviceConfig = buildResolvedOnDeviceConfig(app, mode)

            // Exclude the initial static welcome greeting (`dropWhile { !it.isUser }`) so on-device
            // Gemini Nano keeps a tight, high-signal context window.
            val dialogueTurns = historyMessages
                .dropWhile { !it.isUser }
                .filter { it.text.isNotBlank() && !it.isStreaming }

            val useSinglePromptForNano = mode == InferenceMode.ONLY_ON_DEVICE ||
                (mode == InferenceMode.PREFER_ON_DEVICE && lastKnownOnDeviceAvailable)

            // Isolate A2UI custom catalog directive strictly to Cloud turns so On-Device Nano stays lean.
            val systemInstructionText = if (!useSinglePromptForNano && mode != InferenceMode.ONLY_ON_DEVICE) {
                "$baseSystemInstruction\n\n${A2uiCatalogSpec.buildCloudPromptDirective(language == AppLanguage.EN)}"
            } else {
                baseSystemInstruction
            }

            val model = aiService.generativeModel(
                modelName = cloudModelName,
                systemInstruction = content { text(systemInstructionText) },
                onDeviceConfig = onDeviceConfig
            )

            val responseFlow = if (useSinglePromptForNano) {
                val recentTurns = dialogueTurns.takeLast(4)
                val formattedPrompt = if (recentTurns.isEmpty()) {
                    userPrompt
                } else {
                    val studentLabel = if (language == AppLanguage.EN) "Student" else "Siswa"
                    val transcript = recentTurns.joinToString("\n") { msg ->
                        val speaker = if (msg.isUser) studentLabel else "Guru-Sobat"
                        "$speaker: ${msg.text.trim()}"
                    }
                    "$transcript\n$studentLabel: $userPrompt"
                }
                model.generateContentStream(formattedPrompt)
            } else {
                val chatHistory = dialogueTurns.takeLast(8).map { msg ->
                    content(role = if (msg.isUser) "user" else "model") {
                        text(msg.text)
                    }
                }
                model.startChat(history = chatHistory).sendMessageStream(userPrompt)
            }

            responseFlow.collect { chunk ->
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
            Log.w(
                TAG,
                "streamSocraticChat error in mode=${effectiveModeOption.id} (${e.javaClass.simpleName}): ${e.message}",
                e
            )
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
        val systemInstructionText = buildString {
            append(
                SocraticGuardrailEngine.buildSystemPrompt(
                    scaffolding = ScaffoldingLevel.ADAPTIVE,
                    language = language
                )
            )
            append("\n\n")
            append(A2uiCatalogSpec.buildCloudPromptDirective(language == AppLanguage.EN))
        }
        val app = ensureFirebaseApp()
        if (app != null) {
            try {
                val aiService = Firebase.ai(app = app, backend = GenerativeBackend.googleAI())
                val visionMode = if (selectedMode == HybridModeOption.ONLY_ON_DEVICE) {
                    InferenceMode.ONLY_ON_DEVICE
                } else {
                    InferenceMode.PREFER_IN_CLOUD
                }
                val model = aiService.generativeModel(
                    modelName = cloudModelName,
                    systemInstruction = content { text(systemInstructionText) },
                    onDeviceConfig = buildResolvedOnDeviceConfig(app, visionMode)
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
            } catch (e: Exception) {
                Log.w(TAG, "analyzeMultimodalMathImage failed: ${e.message}", e)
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
                val mode = mapInferenceMode(selectedMode)
                val model = aiService.generativeModel(
                    modelName = cloudModelName,
                    onDeviceConfig = buildResolvedOnDeviceConfig(app, mode)
                )
                val response = model.generateContent(prompt)
                val text = response.text?.ifBlank { null }
                if (text != null) {
                    val src = mapSdkInferenceSource(response.inferenceSource, selectedMode)
                    return SocraticGuardrailEngine.formatMathTextForDisplay(text) to src
                }
            } catch (e: Exception) {
                Log.w(TAG, "generateDifferentiatedLessonPlan failed: ${e.message}", e)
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
            Log.w(TAG, "FirebaseApp unavailable during testHybridConnection (nanoState=$nanoState)")
            val msg = if (appLanguage == AppLanguage.EN) {
                "Cloud service is currently unreachable. Offline Socratic guidance remains ready for your study session."
            } else {
                "Layanan Cloud sedang tidak terjangkau. Panduan belajar Sokratik offline tetap siap digunakan."
            }
            return HybridConnectionTestResult(
                success = false,
                source = InferenceSourceType.LOCAL_SIMULATION,
                modelName = cloudModelName,
                modeLabel = selectedMode.localizedTitle(appLanguage),
                latencyMs = elapsed,
                sampleReply = "",
                errorDetail = msg
            )
        }

        return try {
            val aiService = Firebase.ai(app = app, backend = GenerativeBackend.googleAI())
            val onDeviceConfig = buildResolvedOnDeviceConfig(app, mode)
            val model = aiService.generativeModel(
                modelName = cloudModelName,
                onDeviceConfig = onDeviceConfig
            )
            val prompt = if (appLanguage == AppLanguage.EN) {
                "Reply in 1 short sentence: Why does the Socratic method help students learn math?"
            } else {
                "Jawab dalam 1 kalimat Bahasa Indonesia: Apa manfaat metode Sokrates dalam belajar matematika?"
            }
            val response = model.generateContent(prompt)
            val elapsed = System.currentTimeMillis() - start
            val actualSrc = mapSdkInferenceSource(response.inferenceSource, selectedMode)
            val activeModelDisplay = if (actualSrc == InferenceSourceType.ON_DEVICE) {
                val opt = resolvedOnDeviceOption ?: OnDeviceModelOption.PREVIEW_FAST
                "AICore • ${modelOptionDisplayName(opt)}"
            } else {
                cloudModelName
            }
            HybridConnectionTestResult(
                success = true,
                source = actualSrc,
                modelName = activeModelDisplay,
                modeLabel = selectedMode.localizedTitle(appLanguage),
                latencyMs = elapsed,
                sampleReply = response.text ?: "Koneksi AI aktif."
            )
        } catch (e: Exception) {
            Log.w(TAG, "testHybridConnection failed: ${e.message}", e)
            val elapsed = System.currentTimeMillis() - start
            val fallbackErr = if (appLanguage == AppLanguage.EN) {
                "Could not reach the AI service right now. Please check your network connection or switch to On-Device mode."
            } else {
                "Belum dapat terhubung ke layanan AI saat ini. Periksa koneksi internet Anda atau gunakan mode di perangkat."
            }
            HybridConnectionTestResult(
                success = false,
                source = InferenceSourceType.LOCAL_SIMULATION,
                modelName = cloudModelName,
                modeLabel = selectedMode.localizedTitle(appLanguage),
                latencyMs = elapsed,
                sampleReply = "",
                errorDetail = fallbackErr
            )
        }
    }
}
