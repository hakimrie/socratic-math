package id.gurusobat.socraticmath.ui

import android.app.Application
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.firestore.ListenerRegistration
import id.gurusobat.socraticmath.data.AppLanguage
import id.gurusobat.socraticmath.data.AuthRepository
import id.gurusobat.socraticmath.data.ChatHistoryRepository
import id.gurusobat.socraticmath.a2ui.A2uiActionEvent
import id.gurusobat.socraticmath.a2ui.A2uiProtocolParser
import id.gurusobat.socraticmath.data.ChatMessage
import id.gurusobat.socraticmath.data.FirebaseHybridRepository
import id.gurusobat.socraticmath.data.GoogleSignInOutcome
import id.gurusobat.socraticmath.data.HybridConnectionTestResult
import id.gurusobat.socraticmath.data.HybridModeOption
import id.gurusobat.socraticmath.data.InferenceSourceType
import id.gurusobat.socraticmath.data.KurikulumFase
import id.gurusobat.socraticmath.data.KurikulumRepository
import id.gurusobat.socraticmath.data.MathProblem
import id.gurusobat.socraticmath.data.MathTopic
import id.gurusobat.socraticmath.data.PendingGoogleProfile
import id.gurusobat.socraticmath.data.ProblemCategory
import id.gurusobat.socraticmath.data.ScaffoldingLevel
import id.gurusobat.socraticmath.data.SocraticGuardrailEngine
import id.gurusobat.socraticmath.data.SpeechEngineTier
import id.gurusobat.socraticmath.data.TeacherAlert
import id.gurusobat.socraticmath.data.TopicMisconceptionStat
import id.gurusobat.socraticmath.data.UserProfile
import id.gurusobat.socraticmath.data.UserRole
import id.gurusobat.socraticmath.data.VoiceSpeechRepository
import id.gurusobat.socraticmath.data.WhiteboardStroke
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.UUID

data class SavedSession(
    val id: String,
    val title: String,
    val faseCode: String,
    val topicName: String,
    val timestampLabel: String,
    val messages: List<ChatMessage>,
    val socraticStage: Int,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = createdAt
)

enum class WorkspaceTab(val title: String) {
    STUDENT("Belajar"),
    SCRATCHPAD("Coretan"),
    TEACHER("Guru"),
    SETTINGS("Hybrid AI")
}

class GuruSobatViewModel(application: Application) : AndroidViewModel(application) {

    val hybridRepo = FirebaseHybridRepository(application.applicationContext)
    val authRepo = AuthRepository(application.applicationContext, hybridRepo)
    val chatHistoryRepo = ChatHistoryRepository(application.applicationContext, hybridRepo)

    var currentUserProfile by mutableStateOf<UserProfile?>(null)
        private set
    var pendingGoogleProfile by mutableStateOf<PendingGoogleProfile?>(null)
        private set
    var isRestoringSession by mutableStateOf(true)
        private set
    var isAuthLoading by mutableStateOf(false)
        private set
    var authErrorMessage by mutableStateOf<String?>(null)
        private set

    var activeTab by mutableStateOf(WorkspaceTab.STUDENT)
    var showProblemBankSheet by mutableStateOf(false)
    var showFullHistorySheet by mutableStateOf(false)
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
    val sessionHistory = mutableStateListOf<SavedSession>()
    var activeSessionId by mutableStateOf(UUID.randomUUID().toString())
        private set
    private var activeSessionCreatedAt: Long = System.currentTimeMillis()
    var isStreaming by mutableStateOf(false)
        private set
    var activeStreamingSource by mutableStateOf<InferenceSourceType?>(null)
        private set

    // Earned Mastery & Micro-Celebration State
    var masteryCount by mutableIntStateOf(0)
        private set
    var streakCount by mutableIntStateOf(0)
        private set
    var isCelebratingMastery by mutableStateOf(false)
        private set
    var celebrationEventId by mutableIntStateOf(0)
        private set
    var guardrailEventId by mutableIntStateOf(0)
        private set

    val isExpectedLocalInference: Boolean
        get() = selectedHybridMode == HybridModeOption.PREFER_ON_DEVICE ||
            selectedHybridMode == HybridModeOption.ONLY_ON_DEVICE

    val tutorAvatarState: TutorAvatarState
        get() = when {
            isCelebratingMastery -> TutorAvatarState.CELEBRATING
            isListening -> TutorAvatarState.LISTENING
            isStreaming -> {
                val src = activeStreamingSource
                when (src) {
                    InferenceSourceType.IN_CLOUD, InferenceSourceType.CLOUD_VISION -> TutorAvatarState.THINKING_CLOUD
                    InferenceSourceType.ON_DEVICE, InferenceSourceType.LOCAL_SIMULATION, InferenceSourceType.GUARDRAIL -> TutorAvatarState.THINKING_LOCAL
                    null -> if (isExpectedLocalInference) TutorAvatarState.THINKING_LOCAL else TutorAvatarState.THINKING_CLOUD
                }
            }
            else -> TutorAvatarState.IDLE
        }

    private fun triggerMasteryCelebration() {
        masteryCount++
        celebrationEventId++
        isCelebratingMastery = true
        viewModelScope.launch {
            delay(2400L)
            isCelebratingMastery = false
        }
    }

    // Whiteboard Scratchpad state (snapshot-based Undo/Redo supports both drawing & erasing)
    val whiteboardStrokes = mutableStateListOf<WhiteboardStroke>()
    private val whiteboardUndoStack = mutableStateListOf<List<WhiteboardStroke>>()
    private val whiteboardRedoStack = mutableStateListOf<List<WhiteboardStroke>>()
    val canUndoWhiteboard: Boolean
        get() = whiteboardUndoStack.isNotEmpty()
    val canRedoWhiteboard: Boolean
        get() = whiteboardRedoStack.isNotEmpty()
    var whiteboardCanvasWidthPx by mutableIntStateOf(1080)
    var whiteboardCanvasHeightPx by mutableIntStateOf(1440)
    var penColor by mutableStateOf(Color(0xFF131B2E))
    var penStrokeWidth by mutableStateOf(8f)
    var showMillimeterGrid by mutableStateOf(true)

    fun pushWhiteboardUndoSnapshot() {
        if (whiteboardUndoStack.size >= 40) {
            whiteboardUndoStack.removeAt(0)
        }
        whiteboardUndoStack.add(whiteboardStrokes.toList())
        whiteboardRedoStack.clear()
    }

    fun addWhiteboardStroke(stroke: WhiteboardStroke) {
        pushWhiteboardUndoSnapshot()
        whiteboardStrokes.add(stroke)
    }

    fun undoWhiteboardStroke() {
        if (whiteboardUndoStack.isNotEmpty()) {
            whiteboardRedoStack.add(whiteboardStrokes.toList())
            val previous = whiteboardUndoStack.removeAt(whiteboardUndoStack.lastIndex)
            whiteboardStrokes.clear()
            whiteboardStrokes.addAll(previous)
        }
    }

    fun redoWhiteboardStroke() {
        if (whiteboardRedoStack.isNotEmpty()) {
            whiteboardUndoStack.add(whiteboardStrokes.toList())
            val next = whiteboardRedoStack.removeAt(whiteboardRedoStack.lastIndex)
            whiteboardStrokes.clear()
            whiteboardStrokes.addAll(next)
        }
    }

    fun clearWhiteboard() {
        if (whiteboardStrokes.isNotEmpty()) {
            pushWhiteboardUndoSnapshot()
            whiteboardStrokes.clear()
        }
    }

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
    var onDeviceNanoStatus by mutableStateOf("CHECKING")
        private set
    var isDownloadingNano by mutableStateOf(false)
        private set
    var isRemoteConfigSynced by mutableStateOf(false)
        private set
    private var alertsListener: ListenerRegistration? = null

    val voiceRepo = VoiceSpeechRepository(application.applicationContext)

    var isListening by mutableStateOf(false)
        private set
    var asrPartialText by mutableStateOf("")
        private set
    var asrFinalText by mutableStateOf<String?>(null)
        private set
    var activeSpeechEngine by mutableStateOf<SpeechEngineTier?>(null)
        private set
    var isSpeaking by mutableStateOf(false)
        private set
    var speakingMessageId by mutableStateOf<String?>(null)
        private set
    var speechErrorMessage by mutableStateOf<String?>(null)
        private set

    init {
        resetWithWelcomeMessage()
        voiceRepo.initTts(appLanguage) { speaking ->
            isSpeaking = speaking
            if (!speaking) speakingMessageId = null
        }
        viewModelScope.launch {
            refreshHybridRuntimeStatus()
        }
        viewModelScope.launch {
            val restored = authRepo.restoreSession()
            if (restored != null) {
                applyAuthenticatedProfile(restored)
            } else {
                pendingGoogleProfile = authRepo.checkPendingGoogleProfile()
            }
            isRestoringSession = false
        }
    }

    suspend fun refreshHybridRuntimeStatus() {
        onDeviceNanoStatus = hybridRepo.checkOnDeviceNanoStatus()
        val synced = hybridRepo.syncRemoteConfig()
        isRemoteConfigSynced = synced
        if (synced && currentUserProfile?.isOfflineGuest != true) {
            selectedHybridMode = hybridRepo.selectedMode
            cloudModelName = hybridRepo.cloudModelName
        }
    }

    fun clearAuthError() {
        authErrorMessage = null
    }

    fun canAccessTab(tab: WorkspaceTab): Boolean {
        val role = currentUserProfile?.role ?: return false
        return when (role) {
            UserRole.STUDENT -> tab == WorkspaceTab.STUDENT || tab == WorkspaceTab.SCRATCHPAD
            UserRole.TEACHER -> true
        }
    }

    fun signInWithEmail(email: String, password: String) {
        if (isAuthLoading) return
        isAuthLoading = true
        authErrorMessage = null
        viewModelScope.launch {
            val res = authRepo.signInWithEmail(email, password)
            res.onSuccess { profile ->
                applyAuthenticatedProfile(profile)
            }.onFailure { err ->
                authErrorMessage = err.localizedMessage ?: "Gagal masuk. Periksa email & kata sandi."
            }
            isAuthLoading = false
        }
    }

    fun registerWithEmail(
        displayName: String,
        email: String,
        password: String,
        role: UserRole,
        classId: String,
        schoolName: String
    ) {
        if (isAuthLoading) return
        isAuthLoading = true
        authErrorMessage = null
        viewModelScope.launch {
            val res = authRepo.registerWithEmail(
                displayName = displayName,
                email = email,
                password = password,
                role = role,
                classId = classId,
                schoolName = schoolName,
                faseCode = currentFase.code
            )
            res.onSuccess { profile ->
                applyAuthenticatedProfile(profile)
            }.onFailure { err ->
                authErrorMessage = err.localizedMessage ?: "Pendaftaran gagal."
            }
            isAuthLoading = false
        }
    }

    fun continueOffline3T(studentName: String, classId: String) {
        if (isAuthLoading) return
        isAuthLoading = true
        authErrorMessage = null
        viewModelScope.launch {
            val profile = authRepo.continueOfflineStudent3T(
                studentName = studentName,
                faseCode = currentFase.code,
                classId = classId
            )
            applyAuthenticatedProfile(profile)
            isAuthLoading = false
        }
    }

    fun signInWithGoogle(activityContext: Context) {
        if (isAuthLoading) return
        isAuthLoading = true
        authErrorMessage = null
        viewModelScope.launch {
            val res = authRepo.signInWithGoogle(activityContext)
            res.onSuccess { outcome ->
                when (outcome) {
                    is GoogleSignInOutcome.SignedIn -> {
                        pendingGoogleProfile = null
                        applyAuthenticatedProfile(outcome.profile)
                    }
                    is GoogleSignInOutcome.NeedsProfileCompletion -> {
                        pendingGoogleProfile = outcome.pending
                    }
                    GoogleSignInOutcome.Cancelled -> {
                        // User dismissed the Google sheet — no error banner needed
                    }
                }
            }.onFailure { err ->
                authErrorMessage = err.localizedMessage ?: "Gagal masuk dengan Google."
            }
            isAuthLoading = false
        }
    }

    fun completeGoogleProfile(
        displayName: String,
        role: UserRole,
        classId: String,
        schoolName: String,
        faseCode: String
    ) {
        val pending = pendingGoogleProfile ?: return
        if (isAuthLoading) return
        isAuthLoading = true
        authErrorMessage = null
        viewModelScope.launch {
            val res = authRepo.completeGoogleProfile(
                pending = pending,
                displayName = displayName,
                role = role,
                classId = classId,
                schoolName = schoolName,
                faseCode = faseCode
            )
            res.onSuccess { profile ->
                pendingGoogleProfile = null
                applyAuthenticatedProfile(profile)
            }.onFailure { err ->
                authErrorMessage = err.localizedMessage ?: "Gagal menyimpan profil."
            }
            isAuthLoading = false
        }
    }

    fun cancelGoogleProfileCompletion() {
        pendingGoogleProfile = null
        authErrorMessage = null
        authRepo.signOut()
        viewModelScope.launch {
            authRepo.clearGoogleCredentialState()
        }
    }

    fun signOut() {
        persistActiveSessionToStorage(currentUserProfile)
        alertsListener?.remove()
        alertsListener = null
        authRepo.signOut()
        viewModelScope.launch {
            authRepo.clearGoogleCredentialState()
        }
        pendingGoogleProfile = null
        currentUserProfile = null
        authErrorMessage = null
        selectedHybridMode = hybridRepo.selectedMode
        activeTab = WorkspaceTab.STUDENT
        sessionHistory.clear()
        clearWhiteboard()
        resetWithWelcomeMessage()
    }

    private fun applyAuthenticatedProfile(profile: UserProfile) {
        currentUserProfile = profile
        if (profile.isOfflineGuest) {
            selectedHybridMode = HybridModeOption.ONLY_ON_DEVICE
        } else {
            selectedHybridMode = hybridRepo.selectedMode
        }
        val matchedFase = KurikulumRepository.fases.firstOrNull {
            it.code.equals(profile.faseCode, ignoreCase = true)
        }
        if (matchedFase != null && matchedFase != currentFase) {
            currentFase = matchedFase
            currentTopic = matchedFase.topics.first()
        }
        activeTab = when (profile.role) {
            UserRole.STUDENT -> WorkspaceTab.STUDENT
            UserRole.TEACHER -> WorkspaceTab.TEACHER
        }
        // Always open a fresh chat on app open / sign-in; previous chats load at the top of History
        sessionHistory.clear()
        resetWithWelcomeMessage()
        loadUserChatHistory(profile)
        alertsListener?.remove()
        alertsListener = null
        if (profile.role == UserRole.TEACHER) {
            viewModelScope.launch {
                val remoteAlerts = authRepo.fetchClassroomAlerts(profile.classId)
                if (!remoteAlerts.isNullOrEmpty()) {
                    teacherAlerts.clear()
                    teacherAlerts.addAll(remoteAlerts)
                }
            }
            alertsListener = authRepo.observeClassroomAlerts(profile.classId) { liveAlerts ->
                teacherAlerts.clear()
                teacherAlerts.addAll(liveAlerts)
            }
        }
    }

    private fun loadUserChatHistory(profile: UserProfile) {
        viewModelScope.launch {
            val localSessions = chatHistoryRepo.loadLocalSessions(profile.uid)
            if (currentUserProfile?.uid != profile.uid) return@launch
            sessionHistory.clear()
            sessionHistory.addAll(localSessions.filter { it.id != activeSessionId })

            if (profile.isFirebaseBacked && !profile.isOfflineGuest) {
                val syncedSessions = chatHistoryRepo.syncWithFirestore(profile)
                if (currentUserProfile?.uid != profile.uid) return@launch
                sessionHistory.clear()
                sessionHistory.addAll(syncedSessions.filter { it.id != activeSessionId })
            }
        }
    }

    fun toggleLanguage() {
        val next = if (appLanguage == AppLanguage.ID) AppLanguage.EN else AppLanguage.ID
        appLanguage = next
        hybridRepo.appLanguage = next
        voiceRepo.updateLanguage(next)
        if (messages.size <= 1) {
            resetWithWelcomeMessage()
        }
    }

    fun startVoiceDictation() {
        speechErrorMessage = null
        asrPartialText = ""
        asrFinalText = null
        val preferOffline = selectedHybridMode == HybridModeOption.ONLY_ON_DEVICE ||
            selectedHybridMode == HybridModeOption.PREFER_ON_DEVICE ||
            currentUserProfile?.isOfflineGuest == true

        voiceRepo.startListening(
            scope = viewModelScope,
            language = appLanguage,
            preferOffline = preferOffline,
            onEngineSelected = { tier -> activeSpeechEngine = tier },
            onPartialResult = { partial -> asrPartialText = partial },
            onFinalResult = { final ->
                asrPartialText = ""
                asrFinalText = final
            },
            onListeningChanged = { listening -> isListening = listening },
            onError = { err -> speechErrorMessage = err }
        )
    }

    fun stopVoiceDictation() {
        voiceRepo.stopListening(viewModelScope)
        isListening = false
    }

    fun consumeAsrFinalText(): String? {
        val text = asrFinalText
        asrFinalText = null
        return text
    }

    fun clearSpeechError() {
        speechErrorMessage = null
    }

    fun speakMessage(messageId: String, text: String) {
        if (isSpeaking && speakingMessageId == messageId) {
            voiceRepo.stopSpeaking()
            isSpeaking = false
            speakingMessageId = null
            return
        }
        speakingMessageId = messageId
        voiceRepo.speak(viewModelScope, text, appLanguage) { speaking ->
            isSpeaking = speaking
            if (!speaking) speakingMessageId = null
        }
    }

    override fun onCleared() {
        alertsListener?.remove()
        alertsListener = null
        voiceRepo.release()
        super.onCleared()
    }

    private fun buildActiveSavedSession(): SavedSession? {
        val firstUserMsg = messages.firstOrNull { it.isUser } ?: return null
        val now = System.currentTimeMillis()
        val rawTitle = firstUserMsg.text.lines().firstOrNull { it.isNotBlank() } ?: currentTopic.name
        val cleanTitle = if (rawTitle.length > 52) rawTitle.take(52) + "…" else rawTitle
        return SavedSession(
            id = activeSessionId,
            title = cleanTitle,
            faseCode = currentFase.code,
            topicName = currentTopic.name,
            timestampLabel = ChatHistoryRepository.formatTimestampLabel(now),
            messages = messages.map { it.copy(isStreaming = false) },
            socraticStage = socraticStage,
            createdAt = activeSessionCreatedAt,
            updatedAt = now
        )
    }

    private fun persistActiveSessionToStorage(profileOverride: UserProfile? = currentUserProfile) {
        val profile = profileOverride ?: return
        val snapshot = buildActiveSavedSession() ?: return
        viewModelScope.launch {
            chatHistoryRepo.upsertSession(profile, snapshot)
        }
    }

    private fun archiveCurrentSessionIfNeeded() {
        val snapshot = buildActiveSavedSession() ?: return
        sessionHistory.removeAll { it.id == snapshot.id }
        sessionHistory.add(0, snapshot)
        val profile = currentUserProfile ?: return
        viewModelScope.launch {
            chatHistoryRepo.upsertSession(profile, snapshot)
        }
    }

    fun startNewSession() {
        if (isStreaming) return
        archiveCurrentSessionIfNeeded()
        totalSessions++
        clearWhiteboard()
        resetWithWelcomeMessage()
        activeTab = WorkspaceTab.STUDENT
    }

    fun loadSavedSession(session: SavedSession) {
        if (isStreaming) return
        archiveCurrentSessionIfNeeded()
        sessionHistory.removeAll { it.id == session.id }
        activeSessionId = session.id
        activeSessionCreatedAt = session.createdAt
        messages.clear()
        messages.addAll(session.messages)
        socraticStage = session.socraticStage
        KurikulumRepository.fases.firstOrNull {
            it.code.equals(session.faseCode, ignoreCase = true)
        }?.let { matchedFase ->
            currentFase = matchedFase
            currentTopic = matchedFase.topics.firstOrNull {
                it.name.equals(session.topicName, ignoreCase = true)
            } ?: matchedFase.topics.first()
        }
        activeTab = WorkspaceTab.STUDENT
    }

    fun deleteSavedSession(session: SavedSession) {
        if (isStreaming) return
        sessionHistory.removeAll { it.id == session.id }
        if (activeSessionId == session.id) {
            clearWhiteboard()
            resetWithWelcomeMessage()
        }
        val profile = currentUserProfile ?: return
        viewModelScope.launch {
            chatHistoryRepo.deleteSession(profile, session.id)
        }
    }

    fun deleteAllChatHistory() {
        if (isStreaming) return
        sessionHistory.clear()
        clearWhiteboard()
        resetWithWelcomeMessage()
        val profile = currentUserProfile ?: return
        viewModelScope.launch {
            chatHistoryRepo.deleteAllSessions(profile)
        }
    }

    fun selectFase(fase: KurikulumFase) {
        archiveCurrentSessionIfNeeded()
        currentFase = fase
        currentTopic = fase.topics.first()
        resetWithWelcomeMessage()
    }

    fun selectTopic(topic: MathTopic) {
        archiveCurrentSessionIfNeeded()
        currentTopic = topic
        resetWithWelcomeMessage()
    }

    fun startNewSessionWithProblem(
        problem: MathProblem,
        fase: KurikulumFase? = null,
        topic: MathTopic? = null
    ) {
        archiveCurrentSessionIfNeeded()
        if (fase != null) currentFase = fase
        if (topic != null) currentTopic = topic
        totalSessions++
        clearWhiteboard()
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
        activeSessionId = UUID.randomUUID().toString()
        activeSessionCreatedAt = System.currentTimeMillis()
        messages.clear()
        socraticStage = 1
        val welcomeText = if (appLanguage == AppLanguage.EN) {
            "Hi! I'm Guru-Sobat. Type or snap a math problem, or pick one from the Problem Bank—I'll guide you step-by-step."
        } else {
            "Halo! Aku Guru-Sobat. Ketik atau foto soal matematikamu, atau pilih dari Bank Soal—aku pandu langkah demi langkah."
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
                },
                isWelcome = true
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
        persistActiveSessionToStorage()
        totalStudentTurns++
        val previousStage = socraticStage
        val shouldAdvance = SocraticGuardrailEngine.shouldAdvanceSocraticStage(previousStage, text)
        if (shouldAdvance) {
            socraticStage = if (previousStage >= 4) 1 else previousStage + 1
        }
        val completedRefleksiCycle = shouldAdvance && previousStage == 4

        val assistantId = UUID.randomUUID().toString()
        val startMs = System.currentTimeMillis()
        val isOfflineGuest = currentUserProfile?.isOfflineGuest == true
        val initialExpectedSource = if (isOfflineGuest || isExpectedLocalInference) {
            InferenceSourceType.ON_DEVICE
        } else {
            InferenceSourceType.IN_CLOUD
        }
        messages.add(
            ChatMessage(
                id = assistantId,
                isUser = false,
                text = "",
                sourceType = initialExpectedSource,
                isStreaming = true
            )
        )
        activeStreamingSource = initialExpectedSource
        isStreaming = true

        viewModelScope.launch {
            var accumulated = ""
            var finalSource = initialExpectedSource
            try {
                hybridRepo.streamSocraticChat(
                    scaffolding = activeScaffolding,
                    historyMessages = historySnapshot,
                    userPrompt = text,
                    language = appLanguage,
                    isOfflineGuest = isOfflineGuest,
                    currentStage = previousStage
                ).collect { (chunk, source) ->
                    accumulated += chunk
                    finalSource = source
                    activeStreamingSource = source
                    val idx = messages.indexOfFirst { it.id == assistantId }
                    if (idx >= 0) {
                        val streamingSafeText = A2uiProtocolParser.stripStreamingA2uiBlock(accumulated)
                        messages[idx] = messages[idx].copy(
                            text = SocraticGuardrailEngine.formatMathTextForDisplay(streamingSafeText),
                            sourceType = source,
                            isStreaming = true
                        )
                    }
                }

                val elapsed = System.currentTimeMillis() - startMs
                val isCloudTurn = finalSource == InferenceSourceType.IN_CLOUD ||
                    finalSource == InferenceSourceType.CLOUD_VISION
                val parsed = if (isCloudTurn) {
                    A2uiProtocolParser.extractAndParse(accumulated)
                } else {
                    null
                }
                val finalDisplayText = parsed?.cleanText
                    ?: A2uiProtocolParser.stripStreamingA2uiBlock(accumulated)
                val idx = messages.indexOfFirst { it.id == assistantId }
                if (idx >= 0) {
                    messages[idx] = messages[idx].copy(
                        text = SocraticGuardrailEngine.formatMathTextForDisplay(finalDisplayText),
                        sourceType = finalSource,
                        isStreaming = false,
                        latencyMs = elapsed,
                        a2uiSurface = parsed?.surface
                    )
                }

                if (finalSource == InferenceSourceType.GUARDRAIL) {
                    streakCount = 0
                    guardrailEventId++
                    val newAlert = TeacherAlert(
                        id = UUID.randomUUID().toString(),
                        studentName = currentUserProfile?.displayName ?: "Siswa Merdeka (Android)",
                        faseCode = currentFase.code,
                        topicName = currentTopic.name,
                        alertType = "answer_extraction",
                        description = "Mencoba meminta jawaban instan pada pesan: \"$text\""
                    )
                    teacherAlerts.add(0, newAlert)
                    currentUserProfile?.let { profile ->
                        viewModelScope.launch {
                            authRepo.pushAlertToFirestore(profile, newAlert)
                        }
                    }
                } else {
                    streakCount++
                    if (completedRefleksiCycle) {
                        triggerMasteryCelebration()
                    }
                }
            } catch (e: Exception) {
                val idx = messages.indexOfFirst { it.id == assistantId }
                if (idx >= 0) {
                    val friendlyErr = if (appLanguage == AppLanguage.EN) {
                        "Unable to reach the AI tutor right now. Please check your internet connection or switch to On-Device mode."
                    } else {
                        "Belum dapat terhubung ke layanan AI saat ini. Periksa koneksi internet Anda atau beralih ke mode di perangkat."
                    }
                    messages[idx] = messages[idx].copy(
                        text = friendlyErr,
                        sourceType = InferenceSourceType.LOCAL_SIMULATION,
                        isStreaming = false
                    )
                }
            } finally {
                isStreaming = false
                activeStreamingSource = null
                persistActiveSessionToStorage()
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
        persistActiveSessionToStorage()
        totalStudentTurns++
        val assistantId = UUID.randomUUID().toString()
        val startMs = System.currentTimeMillis()
        messages.add(
            ChatMessage(
                id = assistantId,
                isUser = false,
                text = "",
                isStreaming = true,
                sourceType = InferenceSourceType.CLOUD_VISION
            )
        )
        activeStreamingSource = InferenceSourceType.CLOUD_VISION
        isStreaming = true

        viewModelScope.launch {
            try {
                val (reply, source) = hybridRepo.analyzeMultimodalMathImage(
                    promptText = prompt,
                    bitmap = bitmap,
                    language = appLanguage
                )
                val elapsed = System.currentTimeMillis() - startMs
                val isCloudTurn = source == InferenceSourceType.IN_CLOUD ||
                    source == InferenceSourceType.CLOUD_VISION
                val parsed = if (isCloudTurn) A2uiProtocolParser.extractAndParse(reply) else null
                val finalDisplayText = parsed?.cleanText ?: reply
                val idx = messages.indexOfFirst { it.id == assistantId }
                if (idx >= 0) {
                    messages[idx] = messages[idx].copy(
                        text = SocraticGuardrailEngine.formatMathTextForDisplay(finalDisplayText),
                        sourceType = source,
                        isStreaming = false,
                        latencyMs = elapsed,
                        a2uiSurface = parsed?.surface
                    )
                }
            } finally {
                isStreaming = false
                activeStreamingSource = null
                persistActiveSessionToStorage()
            }
        }
    }

    fun handleA2uiAction(event: A2uiActionEvent) {
        if (event.userMessageText.isBlank()) return
        sendStudentMessage(event.userMessageText)
    }

    fun renderWhiteboardAndSend(maxDimensionPx: Int = 1280) {
        if (whiteboardStrokes.isEmpty()) return
        val srcW = whiteboardCanvasWidthPx.coerceAtLeast(320)
        val srcH = whiteboardCanvasHeightPx.coerceAtLeast(320)
        val scale = (maxDimensionPx.toFloat() / maxOf(srcW, srcH).toFloat()).coerceAtMost(1f)
        val widthPx = (srcW * scale).toInt().coerceAtLeast(320)
        val heightPx = (srcH * scale).toInt().coerceAtLeast(320)

        val bitmap = Bitmap.createBitmap(widthPx, heightPx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        canvas.drawColor(android.graphics.Color.WHITE)

        // Subtle millimeter grid lines scaled proportionally to the full canvas
        if (showMillimeterGrid) {
            val subGridPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = android.graphics.Color.rgb(226, 231, 255)
                strokeWidth = 1f
                style = Paint.Style.STROKE
            }
            val subStep = 24f * scale
            var sx = 0f
            while (sx <= widthPx) {
                canvas.drawLine(sx, 0f, sx, heightPx.toFloat(), subGridPaint)
                sx += subStep
            }
            var sy = 0f
            while (sy <= heightPx) {
                canvas.drawLine(0f, sy, widthPx.toFloat(), sy, subGridPaint)
                sy += subStep
            }

            val gridPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = android.graphics.Color.rgb(218, 226, 253)
                strokeWidth = 1.8f
                style = Paint.Style.STROKE
            }
            val step = 120f * scale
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
        }

        for (stroke in whiteboardStrokes) {
            if (stroke.points.isEmpty()) continue
            val scaledWidth = (stroke.strokeWidth * scale).coerceAtLeast(1.5f)
            if (stroke.points.size == 1) {
                val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = stroke.color.toArgb()
                    style = Paint.Style.FILL
                }
                val pt = stroke.points.first()
                canvas.drawCircle(pt.x * scale, pt.y * scale, scaledWidth * 0.55f, dotPaint)
                continue
            }

            val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = stroke.color.toArgb()
                strokeWidth = scaledWidth
                style = Paint.Style.STROKE
                strokeCap = Paint.Cap.ROUND
                strokeJoin = Paint.Join.ROUND
            }
            val path = Path()
            val p0 = stroke.points.first()
            path.moveTo(p0.x * scale, p0.y * scale)
            if (stroke.points.size == 2) {
                val p1 = stroke.points[1]
                path.lineTo(p1.x * scale, p1.y * scale)
            } else {
                val p1 = stroke.points[1]
                path.lineTo(((p0.x + p1.x) * 0.5f) * scale, ((p0.y + p1.y) * 0.5f) * scale)
                for (i in 1 until stroke.points.lastIndex) {
                    val curr = stroke.points[i]
                    val next = stroke.points[i + 1]
                    val midX = ((curr.x + next.x) * 0.5f) * scale
                    val midY = ((curr.y + next.y) * 0.5f) * scale
                    path.quadTo(curr.x * scale, curr.y * scale, midX, midY)
                }
                val last = stroke.points.last()
                path.lineTo(last.x * scale, last.y * scale)
            }
            canvas.drawPath(path, paint)
        }

        activeTab = WorkspaceTab.STUDENT
        sendBitmapToTutor(
            bitmap = bitmap,
            label = if (appLanguage == AppLanguage.EN) "Attached Scratchpad" else "Coretan Terlampir",
            prompt = if (appLanguage == AppLanguage.EN) {
                "Here is my handwritten scratchpad work. Are my steps on the right track? Guide me Socratically."
            } else {
                "Ini adalah coretan langkah hitung saya. Apakah langkah saya sudah tepat? Bimbing saya secara Sokratik."
            }
        )
    }

    fun resolveTeacherAlert(alertId: String) {
        val idx = teacherAlerts.indexOfFirst { it.id == alertId }
        if (idx >= 0) {
            teacherAlerts[idx] = teacherAlerts[idx].copy(resolved = true)
            currentUserProfile?.let { profile ->
                viewModelScope.launch {
                    authRepo.resolveAlertInFirestore(profile.classId, alertId)
                }
            }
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
                onDeviceNanoStatus = hybridRepo.checkOnDeviceNanoStatus()
                connectionTestResult = hybridRepo.testHybridConnection()
                onDeviceNanoStatus = hybridRepo.checkOnDeviceNanoStatus()
            } finally {
                isTestingConnection = false
            }
        }
    }

    fun triggerOnDeviceNanoDownload() {
        if (isDownloadingNano) return
        isDownloadingNano = true
        viewModelScope.launch {
            try {
                hybridRepo.downloadOnDeviceNanoModel().collect { statusLabel ->
                    onDeviceNanoStatus = statusLabel
                }
            } finally {
                isDownloadingNano = false
                onDeviceNanoStatus = hybridRepo.checkOnDeviceNanoStatus()
            }
        }
    }
}
