package id.gurusobat.socraticmath.data

import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer as AndroidSpeechRecognizer
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import com.google.mlkit.genai.common.FeatureStatus
import com.google.mlkit.genai.common.audio.AudioSource
import com.google.mlkit.genai.speechrecognition.SpeechRecognition
import com.google.mlkit.genai.speechrecognition.SpeechRecognizer as GenAiSpeechRecognizer
import com.google.mlkit.genai.speechrecognition.SpeechRecognizerOptions
import com.google.mlkit.genai.speechrecognition.SpeechRecognizerResponse
import com.google.mlkit.genai.speechrecognition.speechRecognizerOptions
import com.google.mlkit.genai.speechrecognition.speechRecognizerRequest
import com.google.mlkit.genai.texttospeech.SpeechSynthesis
import com.google.mlkit.genai.texttospeech.SpeechSynthesizer as GenAiSpeechSynthesizer
import com.google.mlkit.genai.texttospeech.SpeechSynthesizerRequest
import com.google.mlkit.genai.texttospeech.SpeechSynthesizerResponse
import com.google.mlkit.genai.texttospeech.VoiceInfo
import com.google.mlkit.genai.texttospeech.speechSynthesizerOptions
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale

enum class SpeechEngineTier(val label: String) {
    ML_KIT_GENAI("ML Kit GenAI (AICore)"),
    ANDROID_ON_DEVICE("Android On-Device Speech"),
    ANDROID_SYSTEM("Android System Speech")
}

object MathSpeechFormatter {
    private val markdownPattern = Regex("""[*_`#]+""")
    private val whitespacePattern = Regex("""\s+""")

    /**
     * Converts mathematical symbols and Markdown formatting into natural spoken Indonesian or English
     * so both ML Kit GenAI TTS and Android system TTS pronounce equations clearly.
     */
    fun prepareForSpeech(rawText: String, language: AppLanguage): String {
        val isEnglish = language == AppLanguage.EN
        val normalized = rawText
            .replace("$$", " ")
            .replace("$", " ")
            .replace(markdownPattern, " ")
            .replace("×", if (isEnglish) " times " else " dikali ")
            .replace("÷", if (isEnglish) " divided by " else " dibagi ")
            .replace("−", if (isEnglish) " minus " else " dikurang ")
            .replace("+", if (isEnglish) " plus " else " ditambah ")
            .replace("=", if (isEnglish) " equals " else " sama dengan ")
            .replace("≠", if (isEnglish) " is not equal to " else " tidak sama dengan ")
            .replace("≤", if (isEnglish) " is less than or equal to " else " kurang dari atau sama dengan ")
            .replace("≥", if (isEnglish) " is greater than or equal to " else " lebih dari atau sama dengan ")
            .replace("²", if (isEnglish) " squared " else " kuadrat ")
            .replace("³", if (isEnglish) " cubed " else " pangkat tiga ")
            .replace("√", if (isEnglish) " square root of " else " akar dari ")
            .replace("π", " pi ")
            .replace("°", if (isEnglish) " degrees " else " derajat ")
            .replace(whitespacePattern, " ")
            .trim()
        return normalized
    }
}

/**
 * Hybrid On-Device ASR & TTS Repository following the Google AI Edge Gallery architecture:
 * - Tier 1: ML Kit GenAI Speech Recognition & Text-to-Speech (AICore-backed, 0 MB APK impact)
 * - Tier 2: Universal Android On-Device / System SpeechRecognizer & TextToSpeech fallback
 *   so 3T students on mid-range/older Android devices always have working offline voice I/O.
 */
class VoiceSpeechRepository(private val context: Context) {

    private val mainHandler = Handler(Looper.getMainLooper())

    // Tier 1: ML Kit GenAI clients
    private var genAiRecognizer: GenAiSpeechRecognizer? = null
    private var genAiSynthesizer: GenAiSpeechSynthesizer? = null
    private var asrJob: Job? = null
    private var ttsJob: Job? = null

    // Tier 2: Universal Android fallback clients
    private var fallbackRecognizer: AndroidSpeechRecognizer? = null
    private var fallbackTts: TextToSpeech? = null
    private var fallbackTtsReady = false
    private var currentLanguage: AppLanguage = AppLanguage.ID

    private val speechAudioAttributes: AudioAttributes by lazy {
        AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_ASSISTANCE_ACCESSIBILITY)
            .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
            .build()
    }

    fun initTts(language: AppLanguage, onSpeakingStateChanged: (Boolean) -> Unit) {
        currentLanguage = language
        try {
            fallbackTts = TextToSpeech(context.applicationContext) { status ->
                if (status == TextToSpeech.SUCCESS) {
                    applyFallbackTtsLocale(language)
                    fallbackTts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                        override fun onStart(utteranceId: String?) {
                            mainHandler.post { onSpeakingStateChanged(true) }
                        }

                        override fun onDone(utteranceId: String?) {
                            mainHandler.post { onSpeakingStateChanged(false) }
                        }

                        @Deprecated("Deprecated in Java")
                        override fun onError(utteranceId: String?) {
                            mainHandler.post { onSpeakingStateChanged(false) }
                        }
                    })
                } else {
                    fallbackTtsReady = false
                }
            }
        } catch (_: Exception) {
            fallbackTtsReady = false
        }
    }

    fun updateLanguage(language: AppLanguage) {
        currentLanguage = language
        applyFallbackTtsLocale(language)
        // Recreate GenAI clients on next use so they pick up the updated locale
        try {
            genAiSynthesizer?.close()
        } catch (_: Exception) {
        }
        genAiSynthesizer = null
    }

    private fun applyFallbackTtsLocale(language: AppLanguage) {
        val locale = localeFor(language)
        val res = fallbackTts?.setLanguage(locale)
        fallbackTtsReady = res != TextToSpeech.LANG_MISSING_DATA && res != TextToSpeech.LANG_NOT_SUPPORTED
    }

    private fun localeFor(language: AppLanguage): Locale {
        return if (language == AppLanguage.EN) Locale.US else Locale.forLanguageTag("id-ID")
    }

    /**
     * Starts streaming on-device ASR. Prefers ML Kit GenAI Speech Recognition (AICore)
     * when available on the device, and seamlessly falls back to Android SpeechRecognizer.
     */
    fun startListening(
        scope: CoroutineScope,
        language: AppLanguage,
        preferOffline: Boolean,
        onEngineSelected: (SpeechEngineTier) -> Unit,
        onPartialResult: (String) -> Unit,
        onFinalResult: (String) -> Unit,
        onListeningChanged: (Boolean) -> Unit,
        onError: (String) -> Unit
    ) {
        stopListening(scope)
        currentLanguage = language
        val targetLocale = localeFor(language)

        asrJob = scope.launch {
            val usedGenAi = tryStartGenAiAsr(
                targetLocale = targetLocale,
                onEngineSelected = onEngineSelected,
                onPartialResult = onPartialResult,
                onFinalResult = onFinalResult,
                onListeningChanged = onListeningChanged,
                onError = onError
            )
            if (!usedGenAi) {
                withContext(Dispatchers.Main) {
                    startFallbackAndroidAsr(
                        targetLocale = targetLocale,
                        preferOffline = preferOffline,
                        onEngineSelected = onEngineSelected,
                        onPartialResult = onPartialResult,
                        onFinalResult = onFinalResult,
                        onListeningChanged = onListeningChanged,
                        onError = onError
                    )
                }
            }
        }
    }

    private suspend fun tryStartGenAiAsr(
        targetLocale: Locale,
        onEngineSelected: (SpeechEngineTier) -> Unit,
        onPartialResult: (String) -> Unit,
        onFinalResult: (String) -> Unit,
        onListeningChanged: (Boolean) -> Unit,
        onError: (String) -> Unit
    ): Boolean {
        return try {
            val options = speechRecognizerOptions {
                locale = targetLocale
                preferredMode = SpeechRecognizerOptions.Mode.MODE_ADVANCED
            }
            val recognizer = SpeechRecognition.getClient(options)
            genAiRecognizer = recognizer

            val status = recognizer.checkStatus()
            if (status == FeatureStatus.UNAVAILABLE) {
                recognizer.close()
                genAiRecognizer = null
                return false
            }

            if (status == FeatureStatus.DOWNLOADABLE || status == FeatureStatus.DOWNLOADING) {
                // Trigger background download for future sessions while falling back immediately
                recognizer.download()
                return false
            }

            withContext(Dispatchers.Main) {
                onEngineSelected(SpeechEngineTier.ML_KIT_GENAI)
                onListeningChanged(true)
            }

            val request = speechRecognizerRequest {
                audioSource = AudioSource.fromMic()
            }

            recognizer.startRecognition(request).collectLatest { response ->
                withContext(Dispatchers.Main) {
                    when (response) {
                        is SpeechRecognizerResponse.PartialTextResponse -> {
                            if (response.text.isNotBlank()) {
                                onPartialResult(response.text)
                            }
                        }
                        is SpeechRecognizerResponse.FinalTextResponse -> {
                            onFinalResult(response.text)
                            onListeningChanged(false)
                        }
                        is SpeechRecognizerResponse.CompletedResponse -> {
                            onListeningChanged(false)
                        }
                        is SpeechRecognizerResponse.ErrorResponse -> {
                            onListeningChanged(false)
                            onError(response.e.message ?: "Speech recognition error")
                        }
                        is SpeechRecognizerResponse.AudioLevelResponse -> Unit
                    }
                }
            }
            true
        } catch (_: Throwable) {
            try {
                genAiRecognizer?.close()
            } catch (_: Exception) {
            }
            genAiRecognizer = null
            false
        }
    }

    private fun startFallbackAndroidAsr(
        targetLocale: Locale,
        preferOffline: Boolean,
        onEngineSelected: (SpeechEngineTier) -> Unit,
        onPartialResult: (String) -> Unit,
        onFinalResult: (String) -> Unit,
        onListeningChanged: (Boolean) -> Unit,
        onError: (String) -> Unit
    ) {
        try {
            val useOnDevice = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                AndroidSpeechRecognizer.isOnDeviceRecognitionAvailable(context)

            val recognizer = if (useOnDevice && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                onEngineSelected(SpeechEngineTier.ANDROID_ON_DEVICE)
                AndroidSpeechRecognizer.createOnDeviceSpeechRecognizer(context)
            } else {
                if (!AndroidSpeechRecognizer.isRecognitionAvailable(context)) {
                    onListeningChanged(false)
                    onError(
                        if (currentLanguage == AppLanguage.EN)
                            "Speech recognition service is not available on this device."
                        else
                            "Layanan pengenalan suara belum tersedia di perangkat ini."
                    )
                    return
                }
                onEngineSelected(SpeechEngineTier.ANDROID_SYSTEM)
                AndroidSpeechRecognizer.createSpeechRecognizer(context)
            }

            fallbackRecognizer?.destroy()
            fallbackRecognizer = recognizer

            recognizer.setRecognitionListener(object : RecognitionListener {
                override fun onReadyForSpeech(params: Bundle?) {
                    onListeningChanged(true)
                }

                override fun onBeginningOfSpeech() = Unit
                override fun onRmsChanged(rmsdB: Float) = Unit
                override fun onBufferReceived(buffer: ByteArray?) = Unit
                override fun onEndOfSpeech() = Unit

                override fun onError(error: Int) {
                    onListeningChanged(false)
                    if (error != AndroidSpeechRecognizer.ERROR_CLIENT &&
                        error != AndroidSpeechRecognizer.ERROR_NO_MATCH
                    ) {
                        val msg = if (currentLanguage == AppLanguage.EN) {
                            "Voice input error (code $error). Please try again."
                        } else {
                            "Gagal mengenali suara (kode $error). Silakan coba lagi."
                        }
                        onError(msg)
                    }
                }

                override fun onResults(results: Bundle?) {
                    val matches = results?.getStringArrayList(AndroidSpeechRecognizer.RESULTS_RECOGNITION)
                    val text = matches?.firstOrNull().orEmpty()
                    if (text.isNotBlank()) {
                        onFinalResult(text)
                    }
                    onListeningChanged(false)
                }

                override fun onPartialResults(partialResults: Bundle?) {
                    val matches = partialResults?.getStringArrayList(AndroidSpeechRecognizer.RESULTS_RECOGNITION)
                    val text = matches?.firstOrNull().orEmpty()
                    if (text.isNotBlank()) {
                        onPartialResult(text)
                    }
                }

                override fun onEvent(eventType: Int, params: Bundle?) = Unit
            })

            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, targetLocale.toLanguageTag())
                putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
                if (preferOffline) {
                    putExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE, true)
                }
            }
            onListeningChanged(true)
            recognizer.startListening(intent)
        } catch (e: Exception) {
            onListeningChanged(false)
            onError(e.localizedMessage ?: "Failed to start microphone")
        }
    }

    fun stopListening(scope: CoroutineScope) {
        asrJob?.cancel()
        asrJob = null

        scope.launch {
            try {
                genAiRecognizer?.stopRecognition()
            } catch (_: Exception) {
            }
        }
        mainHandler.post {
            try {
                fallbackRecognizer?.stopListening()
            } catch (_: Exception) {
            }
        }
    }

    /**
     * Speaks a tutor response using ML Kit GenAI Text-to-Speech (AICore) when supported,
     * falling back to Android TextToSpeech with math-aware verbalization.
     */
    fun speak(
        scope: CoroutineScope,
        rawText: String,
        language: AppLanguage,
        onSpeakingStateChanged: (Boolean) -> Unit
    ) {
        stopSpeaking()
        currentLanguage = language
        val cleanText = MathSpeechFormatter.prepareForSpeech(rawText, language)
        if (cleanText.isBlank()) return

        ttsJob = scope.launch {
            val usedGenAi = trySpeakGenAi(cleanText, language, onSpeakingStateChanged)
            if (!usedGenAi) {
                withContext(Dispatchers.Main) {
                    if (fallbackTtsReady) {
                        fallbackTts?.speak(cleanText, TextToSpeech.QUEUE_FLUSH, null, "guru_sobat_tts")
                    } else {
                        onSpeakingStateChanged(false)
                    }
                }
            }
        }
    }

    private suspend fun trySpeakGenAi(
        cleanText: String,
        language: AppLanguage,
        onSpeakingStateChanged: (Boolean) -> Unit
    ): Boolean {
        return try {
            val targetLocale = localeFor(language)
            val synthesizer = genAiSynthesizer ?: SpeechSynthesis.getClient(
                speechSynthesizerOptions(targetLocale) {
                    setVoiceFallbackEnabled(true)
                }
            ).also { genAiSynthesizer = it }

            val voices: List<VoiceInfo> = synthesizer.getSupportedVoices(targetLocale)
            val voice = voices.firstOrNull() ?: return false
            val status = synthesizer.checkStatus(voice)
            if (status != FeatureStatus.AVAILABLE) {
                if (status == FeatureStatus.DOWNLOADABLE) {
                    synthesizer.download(voice)
                }
                return false
            }

            val request = SpeechSynthesizerRequest(
                SpeechSynthesizerRequest.Input.Text(cleanText, voice),
                speechAudioAttributes,
                SpeechSynthesizerRequest.QueueMode.QUEUE_FLUSH
            )

            synthesizer.synthesize(request).collectLatest { response ->
                withContext(Dispatchers.Main) {
                    when (response) {
                        is SpeechSynthesizerResponse.StatusUpdate -> {
                            when (response.status) {
                                SpeechSynthesizerResponse.Status.START -> onSpeakingStateChanged(true)
                                SpeechSynthesizerResponse.Status.STOP,
                                SpeechSynthesizerResponse.Status.DONE -> onSpeakingStateChanged(false)
                            }
                        }
                        is SpeechSynthesizerResponse.Error -> {
                            onSpeakingStateChanged(false)
                        }
                        is SpeechSynthesizerResponse.AudioAvailable -> Unit
                    }
                }
            }
            true
        } catch (_: Throwable) {
            false
        }
    }

    fun stopSpeaking() {
        ttsJob?.cancel()
        ttsJob = null
        try {
            genAiSynthesizer?.stop()
        } catch (_: Exception) {
        }
        try {
            fallbackTts?.stop()
        } catch (_: Exception) {
        }
    }

    fun release() {
        asrJob?.cancel()
        ttsJob?.cancel()
        try {
            genAiRecognizer?.close()
        } catch (_: Exception) {
        }
        try {
            genAiSynthesizer?.close()
        } catch (_: Exception) {
        }
        mainHandler.post {
            try {
                fallbackRecognizer?.destroy()
            } catch (_: Exception) {
            }
        }
        try {
            fallbackTts?.stop()
            fallbackTts?.shutdown()
        } catch (_: Exception) {
        }
    }
}
