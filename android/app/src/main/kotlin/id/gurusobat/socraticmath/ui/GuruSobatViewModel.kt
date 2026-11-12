package id.gurusobat.socraticmath.ui

import android.app.Application
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.speech.tts.TextToSpeech
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import id.gurusobat.socraticmath.data.AppLanguage
import id.gurusobat.socraticmath.data.ChatMessage
import id.gurusobat.socraticmath.data.FirebaseHybridRepository
import id.gurusobat.socraticmath.data.HybridConnectionTestResult
import id.gurusobat.socraticmath.data.HybridModeOption
import id.gurusobat.socraticmath.data.InferenceSourceType
import id.gurusobat.socraticmath.data.KurikulumFase
import id.gurusobat.socraticmath.data.KurikulumRepository
import id.gurusobat.socraticmath.data.MathProblem
import id.gurusobat.socraticmath.data.MathTopic
import id.gurusobat.socraticmath.data.ProblemCategory
import id.gurusobat.socraticmath.data.ScaffoldingLevel
import id.gurusobat.socraticmath.data.SocraticGuardrailEngine
import id.gurusobat.socraticmath.data.TeacherAlert
import id.gurusobat.socraticmath.data.TopicMisconceptionStat
import id.gurusobat.socraticmath.data.WhiteboardStroke
import kotlinx.coroutines.launch
import java.util.Locale
import java.util.UUID

enum class WorkspaceTab(val title: String) {
    STUDENT("Ruang Siswa"),
    TEACHER("Diagnostik Guru"),
    SETTINGS("Arsitektur AI")
}

class GuruSobatViewModel(application: Application) : AndroidViewModel(application) {

    val hybridRepo = FirebaseHybridRepository(application.applicationContext)

    var activeTab by mutableStateOf(WorkspaceTab.STUDENT)
    var appLanguage by mutableStateOf(hybridRepo.appLanguage)
        private set
    var currentFase by mutableStateOf(KurikulumRepository.getFaseById("fase_d"))
        private set
    var currentTopic by mutableStateOf(currentFase.topics.first())
        private set
    var activeCategory by mutableStateOf(ProblemCategory.ALL)
    var activeScaffolding by mutableStateOf(ScaffoldingLevel.ADAPTIVE)

    // Socratic 4-stage progress (1: Pahami, 2: Strategi, 3: Hitung, 4: Refleksi)
    var socraticStage by mutableIntStateOf(1)
        private set

    val messages = mutableStateListOf<ChatMessage>()
    var isStreaming by mutableStateOf(false)
        private set

    // Whiteboard Scratchpad state
    val whiteboardStrokes = mutableStateListOf<WhiteboardStroke>()
    var penColor by mutableStateOf(Color(0xFF1E3A8A))
    var penStrokeWidth by mutableStateOf(8f)

    // Teacher Diagnostic & Co-Pilot state
    var totalSessions by mutableIntStateOf(3)
        private set
    var totalStudentTurns by mutableIntStateOf(12)
        private set
    val teacherAlerts = mutableStateListOf(
        TeacherAlert(
            id = "alert_1",
            studentName = "Budi Santoso",
            faseCode = "Fase D",
            topicName = "Persamaan Linear Satu Variabel (PLSV)",
            alertType = "cognitive_loop",
            description = "Mengalami kebuntuan saat memindahkan suku negatif -7 ke ruas kanan pada persamaan 3x - 7 = 14."
        ),
        TeacherAlert(
            id = "alert_2",
            studentName = "Siti Aminah",
            faseCode = "Fase D",
            topicName = "Teorema Pythagoras & Segitiga Siku-Siku",
            alertType = "answer_extraction",
            description = "Mencoba meminta jawaban akhir langsung ('kasih tahu jawabannya') tanpa menulis langkah kuadrat sisi."
        )
    )

    val misconceptionStats = mutableStateListOf(
        TopicMisconceptionStat("fase_d_plsv", "Persamaan Linear Satu Variabel (PLSV)", "Fase D", 7, 18),
        TopicMisconceptionStat("fase_d_pythagoras", "Teorema Pythagoras & Segitiga Siku-Siku", "Fase D", 4, 14),
        TopicMisconceptionStat("fase_e_kuadrat", "Persamaan & Fungsi Kuadrat", "Fase E", 5, 11),
        TopicMisconceptionStat("fase_c_skala", "Rasio, Proporsi & Skala Peta Nusantara", "Fase C", 2, 10)
    )

    var generatedLessonPlan by mutableStateOf<String?>(null)
        private set
    var lessonPlanSource by mutableStateOf<InferenceSourceType?>(null)
        private set
    var isGeneratingLessonPlan by mutableStateOf(false)
        private set

    // Settings state
    var selectedHybridMode by mutableStateOf(hybridRepo.selectedMode)
    var cloudModelName by mutableStateOf(hybridRepo.cloudModelName)
    var firebaseApiKey by mutableStateOf(hybridRepo.apiKey)
    var firebaseProjectId by mutableStateOf(hybridRepo.projectId)
    var firebaseAppId by mutableStateOf(hybridRepo.applicationId)
    var enableAppCheckDebug by mutableStateOf(hybridRepo.enableAppCheckDebug)

    var isTestingConnection by mutableStateOf(false)
        private set
    var connectionTestResult by mutableStateOf<HybridConnectionTestResult?>(null)
        private set

    private var tts: TextToSpeech? = null
    private var ttsReady = false

    init {
        resetWithWelcomeMessage()
        initTextToSpeech(application)
    }

    private fun initTextToSpeech(app: Application) {
        try {
            tts = TextToSpeech(app.applicationContext) { status ->
                if (status == TextToSpeech.SUCCESS) {
                    applyTtsLocale(appLanguage)
                }
            }
        } catch (_: Exception) {
            ttsReady = false
        }
    }

    private fun applyTtsLocale(lang: AppLanguage) {
        val tag = if (lang == AppLanguage.EN) "en-US" else "id-ID"
        val res = tts?.setLanguage(Locale.forLanguageTag(tag))
        ttsReady = res != TextToSpeech.LANG_MISSING_DATA && res != TextToSpeech.LANG_NOT_SUPPORTED
    }

    fun toggleLanguage() {
        val next = if (appLanguage == AppLanguage.ID) AppLanguage.EN else AppLanguage.ID
        appLanguage = next
        hybridRepo.appLanguage = next
        applyTtsLocale(next)
        if (messages.size <= 1) {
            resetWithWelcomeMessage()
        }
    }

    fun speakMessage(text: String) {
        if (!ttsReady) return
        val clean = text
            .replace("×", " dikali ")
            .replace("÷", " dibagi ")
            .replace("−", " dikurang ")
            .replace("²", " kuadrat ")
            .replace("³", " pangkat tiga ")
            .replace("√", " akar ")
        tts?.speak(clean, TextToSpeech.QUEUE_FLUSH, null, "guru_sobat_tts")
    }

    override fun onCleared() {
        tts?.stop()
        tts?.shutdown()
        super.onCleared()
    }

    fun selectFase(fase: KurikulumFase) {
        currentFase = fase
        currentTopic = fase.topics.first()
        resetWithWelcomeMessage()
    }

    fun selectTopic(topic: MathTopic) {
        currentTopic = topic
        resetWithWelcomeMessage()
    }

    fun startNewSessionWithProblem(problem: MathProblem) {
        resetWithWelcomeMessage()
        val fullPrompt = buildString {
            if (!problem.culturalContext.isNullOrBlank()) {
                append("[Konteks Nusantara: ${problem.culturalContext}]\n")
            }
            if (!problem.akmStimulus.isNullOrBlank()) {
                append("${problem.akmStimulus}\n")
            }
            append(problem.question)
        }
        sendStudentMessage(fullPrompt)
    }

    fun resetWithWelcomeMessage() {
        messages.clear()
        socraticStage = 1
        val welcomeText = if (appLanguage == AppLanguage.EN) {
            "Hi! I'm Guru-Sobat, your Socratic math companion for ${currentFase.code} (${currentFase.grades}) on ${currentTopic.name}.\n\n" +
                "Remember, I won't give away the final answer—I'll guide you step-by-step. " +
                "Type your own problem, pick one from the Problem Bank, or try this starter:\n\n" +
                "\"${currentTopic.sampleProblem}\"\n\n" +
                "What information do we know first from this problem?"
        } else {
            "Halo! Aku Guru-Sobat, teman belajar matematikamu untuk ${currentFase.code} (${currentFase.grades}) pada topik ${currentTopic.name}.\n\n" +
                "Ingat, aku tidak akan langsung memberikan kunci jawaban akhir, melainkan memandumu langkah demi langkah. " +
                "Coba ketik soalmu, pilih dari Bank Soal Kurikulum Merdeka, atau coba soal pemantik ini:\n\n" +
                "\"${currentTopic.sampleProblem}\"\n\n" +
                "Menurutmu, informasi apa yang pertama kali kita ketahui dari soal tersebut?"
        }
        messages.add(
            ChatMessage(
                id = UUID.randomUUID().toString(),
                isUser = false,
                text = welcomeText,
                sourceType = if (selectedHybridMode == HybridModeOption.PREFER_ON_DEVICE || selectedHybridMode == HybridModeOption.ONLY_ON_DEVICE) {
                    InferenceSourceType.ON_DEVICE
                } else {
                    InferenceSourceType.IN_CLOUD
                }
            )
        )
    }

    fun sendStudentMessage(rawInput: String) {
        val text = rawInput.trim()
        if (text.isEmpty() || isStreaming) return

        val historySnapshot = messages.toList()
        messages.add(
            ChatMessage(
                id = UUID.randomUUID().toString(),
                isUser = true,
                text = text
            )
        )
        totalStudentTurns++
        socraticStage = ((socraticStage % 4) + 1)

        val assistantId = UUID.randomUUID().toString()
        val startMs = System.currentTimeMillis()
        messages.add(
            ChatMessage(
                id = assistantId,
                isUser = false,
                text = "",
                isStreaming = true
            )
        )
        isStreaming = true

        viewModelScope.launch {
            var accumulated = ""
            var finalSource = InferenceSourceType.ON_DEVICE
            try {
                hybridRepo.streamSocraticChat(
                    fase = currentFase,
                    topicName = currentTopic.name,
                    scaffolding = activeScaffolding,
                    historyMessages = historySnapshot,
                    userPrompt = text,
                    language = appLanguage
                ).collect { (chunk, source) ->
                    accumulated += chunk
                    finalSource = source
                    val idx = messages.indexOfFirst { it.id == assistantId }
                    if (idx >= 0) {
                        messages[idx] = messages[idx].copy(
                            text = SocraticGuardrailEngine.formatMathTextForDisplay(accumulated),
                            sourceType = source,
                            isStreaming = true
                        )
                    }
                }

                val elapsed = System.currentTimeMillis() - startMs
                val idx = messages.indexOfFirst { it.id == assistantId }
                if (idx >= 0) {
                    messages[idx] = messages[idx].copy(
                        text = SocraticGuardrailEngine.formatMathTextForDisplay(accumulated),
                        sourceType = finalSource,
                        isStreaming = false,
                        latencyMs = elapsed
                    )
                }

                if (finalSource == InferenceSourceType.GUARDRAIL) {
                    teacherAlerts.add(
                        0,
                        TeacherAlert(
                            id = UUID.randomUUID().toString(),
                            studentName = "Siswa Merdeka (Android)",
                            faseCode = currentFase.code,
                            topicName = currentTopic.name,
                            alertType = "answer_extraction",
                            description = "Mencoba meminta jawaban instan pada pesan: \"$text\""
                        )
                    )
                }
            } catch (e: Exception) {
                val idx = messages.indexOfFirst { it.id == assistantId }
                if (idx >= 0) {
                    messages[idx] = messages[idx].copy(
                        text = "Terjadi kendala saat menjalankan inferensi (${selectedHybridMode.title}): ${e.localizedMessage ?: "Periksa pengaturan model AI."}",
                        sourceType = InferenceSourceType.LOCAL_SIMULATION,
                        isStreaming = false
                    )
                }
            } finally {
                isStreaming = false
            }
        }
    }

    fun sendBitmapToTutor(bitmap: Bitmap, label: String, prompt: String) {
        if (isStreaming) return
        messages.add(
            ChatMessage(
                id = UUID.randomUUID().toString(),
                isUser = true,
                text = prompt,
                attachedBitmap = bitmap,
                attachmentLabel = label
            )
        )
        totalStudentTurns++
        val assistantId = UUID.randomUUID().toString()
        val startMs = System.currentTimeMillis()
        messages.add(
            ChatMessage(
                id = assistantId,
                isUser = false,
                text = "Memeriksa goresan rumus & langkah perhitunganmu...",
                isStreaming = true,
                sourceType = InferenceSourceType.CLOUD_VISION
            )
        )
        isStreaming = true

        viewModelScope.launch {
            try {
                val (reply, source) = hybridRepo.analyzeMultimodalMathImage(
                    fase = currentFase,
                    topicName = currentTopic.name,
                    promptText = prompt,
                    bitmap = bitmap,
                    language = appLanguage
                )
                val elapsed = System.currentTimeMillis() - startMs
                val idx = messages.indexOfFirst { it.id == assistantId }
                if (idx >= 0) {
                    messages[idx] = messages[idx].copy(
                        text = reply,
                        sourceType = source,
                        isStreaming = false,
                        latencyMs = elapsed
                    )
                }
            } finally {
                isStreaming = false
            }
        }
    }

    fun renderWhiteboardAndSend(widthPx: Int = 900, heightPx: Int = 600) {
        if (whiteboardStrokes.isEmpty()) return
        val bitmap = Bitmap.createBitmap(widthPx, heightPx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        canvas.drawColor(android.graphics.Color.WHITE)

        // Subtle grid lines
        val gridPaint = Paint().apply {
            color = android.graphics.Color.rgb(226, 232, 240)
            strokeWidth = 1.5f
            style = Paint.Style.STROKE
        }
        val step = 45f
        var x = 0f
        while (x <= widthPx) {
            canvas.drawLine(x, 0f, x, heightPx.toFloat(), gridPaint)
            x += step
        }
        var y = 0f
        while (y <= heightPx) {
            canvas.drawLine(0f, y, widthPx.toFloat(), y, gridPaint)
            y += step
        }

        for (stroke in whiteboardStrokes) {
            if (stroke.points.isEmpty()) continue
            val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = stroke.color.toArgb()
                strokeWidth = stroke.strokeWidth
                style = Paint.Style.STROKE
                strokeCap = Paint.Cap.ROUND
                strokeJoin = Paint.Join.ROUND
            }
            val path = Path()
            val first = stroke.points.first()
            path.moveTo(first.x, first.y)
            for (pt in stroke.points.drop(1)) {
                path.lineTo(pt.x, pt.y)
            }
            canvas.drawPath(path, paint)
        }

        sendBitmapToTutor(
            bitmap = bitmap,
            label = "Coretan Papan Tulis Matematika",
            prompt = "Ini adalah coretan langkah hitung saya di papan tulis untuk topik ${currentTopic.name}. Apakah langkah saya sudah tepat? Bimbing saya secara Sokratik."
        )
    }

    fun resolveTeacherAlert(alertId: String) {
        val idx = teacherAlerts.indexOfFirst { it.id == alertId }
        if (idx >= 0) {
            teacherAlerts[idx] = teacherAlerts[idx].copy(resolved = true)
        }
    }

    fun generateLessonPlan(fase: KurikulumFase, topicName: String, teacherNotes: String) {
        if (isGeneratingLessonPlan) return
        isGeneratingLessonPlan = true
        viewModelScope.launch {
            try {
                val (plan, src) = hybridRepo.generateDifferentiatedLessonPlan(fase, topicName, teacherNotes, appLanguage)
                generatedLessonPlan = plan
                lessonPlanSource = src
            } finally {
                isGeneratingLessonPlan = false
            }
        }
    }

    fun saveHybridSettings(
        mode: HybridModeOption,
        model: String,
        apiKey: String,
        projectId: String,
        appId: String,
        appCheckDebug: Boolean
    ) {
        selectedHybridMode = mode
        cloudModelName = model
        firebaseApiKey = apiKey
        firebaseProjectId = projectId
        firebaseAppId = appId
        enableAppCheckDebug = appCheckDebug

        hybridRepo.selectedMode = mode
        hybridRepo.cloudModelName = model
        hybridRepo.apiKey = apiKey
        hybridRepo.projectId = projectId
        hybridRepo.applicationId = appId
        hybridRepo.enableAppCheckDebug = appCheckDebug
    }

    fun runHybridConnectionTest() {
        if (isTestingConnection) return
        isTestingConnection = true
        viewModelScope.launch {
            try {
                connectionTestResult = hybridRepo.testHybridConnection()
            } finally {
                isTestingConnection = false
            }
        }
    }
}
