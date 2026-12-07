package com.example.core

import android.app.Activity
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import android.media.ToneGenerator
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.speech.ModelDownloadListener
import android.speech.RecognitionSupport
import android.speech.RecognitionSupportCallback
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.speech.tts.Voice
import android.util.Base64
import android.util.Log
import com.example.data.model.StudyEnvironment
import com.example.data.model.TargetLanguage
import com.example.data.model.TutorAgeGroup
import com.example.data.model.TutorVoiceGender
import com.example.data.model.TutorVoiceStyle
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import kotlinx.coroutines.withTimeoutOrNull
import java.util.Locale
import kotlin.coroutines.cancellation.CancellationException
import kotlin.coroutines.resume

enum class SoundEffect {
    SUCCESS,
    ERROR_BOING,
    LEVEL_UP
}

data class LanguagePackStatus(
    val language: TargetLanguage,
    val ttsInstalled: Boolean,
    val sttInstalled: Boolean,
    val summaryCs: String,
    val ttsDetailCs: String = "",
    val sttDetailCs: String = "",
    val sttCanDownloadOnDevice: Boolean = false
) {
    val hasAllPacks: Boolean get() = ttsInstalled && sttInstalled
}

class SoundAndSpeechManager(private val context: Context) {

    private var tts: TextToSpeech? = null
    private var ttsReady = false
    private val _ttsInitCompleted = MutableStateFlow(false)
    val ttsInitCompleted: StateFlow<Boolean> = _ttsInitCompleted.asStateFlow()
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private var activeSpeechJob: Job? = null
    private var activeListeningJob: Job? = null
    private var localCharProgressJob: Job? = null
    private var pendingLocalSpeakDurationMs: Long = 1800L
    private var activeAudioTrack: AudioTrack? = null
    private val onDeviceInstalledLangCodes = mutableSetOf<String>()

    private var speechRecognizer: SpeechRecognizer? = null
    private val _isListening = MutableStateFlow(false)
    val isListening: StateFlow<Boolean> = _isListening.asStateFlow()

    private val _isSpeaking = MutableStateFlow(false)
    val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()

    private val _speechPlaybackActive = MutableStateFlow(false)
    val speechPlaybackActive: StateFlow<Boolean> = _speechPlaybackActive.asStateFlow()

    private val _spokenCharProgress = MutableStateFlow(1f)
    val spokenCharProgress: StateFlow<Float> = _spokenCharProgress.asStateFlow()

    private val _recognizedText = MutableStateFlow<String?>(null)
    val recognizedText: StateFlow<String?> = _recognizedText.asStateFlow()

    private val _speechError = MutableStateFlow<String?>(null)
    val speechError: StateFlow<String?> = _speechError.asStateFlow()

    private val _needsSystemSpeechDialog = MutableStateFlow(false)
    val needsSystemSpeechDialog: StateFlow<Boolean> = _needsSystemSpeechDialog.asStateFlow()

    init {
        tts = TextToSpeech(context.applicationContext) { status ->
            ttsReady = (status == TextToSpeech.SUCCESS)
            if (ttsReady) {
                tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) {
                        _isSpeaking.value = true
                        _speechPlaybackActive.value = true
                        _spokenCharProgress.value = 0.04f
                        localCharProgressJob?.cancel()
                        val duration = pendingLocalSpeakDurationMs
                        localCharProgressJob = scope.launch {
                            val start = System.currentTimeMillis()
                            while (true) {
                                val elapsed = System.currentTimeMillis() - start
                                val progress = (elapsed.toFloat() / duration.toFloat()).coerceIn(0.04f, 1f)
                                _spokenCharProgress.value = progress
                                if (progress >= 1f) break
                                delay(45L)
                            }
                        }
                    }

                    override fun onDone(utteranceId: String?) {
                        localCharProgressJob?.cancel()
                        _spokenCharProgress.value = 1f
                        _speechPlaybackActive.value = false
                        _isSpeaking.value = false
                    }

                    @Deprecated("Deprecated in Java")
                    override fun onError(utteranceId: String?) {
                        localCharProgressJob?.cancel()
                        _spokenCharProgress.value = 1f
                        _speechPlaybackActive.value = false
                        _isSpeaking.value = false
                    }

                    override fun onError(utteranceId: String?, errorCode: Int) {
                        localCharProgressJob?.cancel()
                        _spokenCharProgress.value = 1f
                        _speechPlaybackActive.value = false
                        _isSpeaking.value = false
                    }
                })
                configureVoiceForLanguage(TargetLanguage.EN, TutorVoiceGender.FEMALE)
            }
            _ttsInitCompleted.value = true
        }
    }

    private fun configureVoiceForLanguage(
        language: TargetLanguage,
        voiceGender: TutorVoiceGender
    ) {
        val engine = tts ?: return
        val locale = Locale.forLanguageTag(language.bcp47Tag)
        val res = engine.setLanguage(locale)
        if (res == TextToSpeech.LANG_MISSING_DATA || res == TextToSpeech.LANG_NOT_SUPPORTED) {
            Log.w("SpeechMgr", "TTS language not fully supported: ${language.bcp47Tag}")
        }

        val availableVoices = runCatching { engine.voices }.getOrNull().orEmpty()
        if (availableVoices.isEmpty()) return

        val matching = availableVoices.filter { v ->
            v.locale?.language.equals(locale.language, ignoreCase = true) &&
                !v.features.contains(TextToSpeech.Engine.KEY_FEATURE_NOT_INSTALLED)
        }
        if (matching.isEmpty()) return

        val bestVoice = matching.maxByOrNull { v ->
            var score = 0
            if (v.locale.country.equals(locale.country, ignoreCase = true)) score += 30
            score += when (v.quality) {
                Voice.QUALITY_VERY_HIGH -> 100
                Voice.QUALITY_HIGH -> 80
                Voice.QUALITY_NORMAL -> 40
                else -> 0
            }
            if (!v.isNetworkConnectionRequired) score += 20
            if (v.latency <= Voice.LATENCY_NORMAL) score += 10
            val lowerName = v.name.lowercase()
            if (lowerName.contains("neural") || lowerName.contains("wavenet") ||
                lowerName.contains("studio") || lowerName.contains("natural") || lowerName.contains("enhanced")
            ) {
                score += 30
            }
            when (voiceGender) {
                TutorVoiceGender.FEMALE -> {
                    if (lowerName.contains("female") || lowerName.contains("-f-") ||
                        lowerName.contains("sfg") || lowerName.contains("tpf") || lowerName.contains("iol")
                    ) score += 15
                }
                TutorVoiceGender.MALE -> {
                    if (lowerName.contains("male") || lowerName.contains("-m-") ||
                        lowerName.contains("iom") || lowerName.contains("tpd")
                    ) score += 15
                }
                TutorVoiceGender.NEUTRAL -> Unit
            }
            score
        }

        if (bestVoice != null) {
            runCatching { engine.voice = bestVoice }
        }
    }

    private fun cleanTextForNaturalSpeech(raw: String): String {
        return raw
            .replace(Regex("\\[AKCE:[^\\]]*]"), " ")
            .replace(Regex("\\[CZ:.*?]", setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL)), " ")
            .replace(Regex("\\[Tip CZ:.*$"), " ")
            .replace(Regex("\\*[^*]+\\*"), " ")
            .replace("...", ", ")
            .replace("—", ", ")
            .replace(Regex("\\s+"), " ")
            .trim()
    }

    private fun isLocalTtsAvailable(language: TargetLanguage): Boolean {
        val engine = tts ?: return false
        if (!ttsReady) return false
        val locale = Locale.forLanguageTag(language.bcp47Tag)
        val avail = runCatching { engine.isLanguageAvailable(locale) }
            .getOrDefault(TextToSpeech.LANG_MISSING_DATA)
        if (avail < TextToSpeech.LANG_AVAILABLE) return false
        val voices = runCatching { engine.voices }.getOrNull().orEmpty()
        if (voices.isEmpty()) return true
        val matching = voices.filter { it.locale?.language.equals(locale.language, ignoreCase = true) }
        if (matching.isEmpty()) return true
        return matching.any { !it.features.contains(TextToSpeech.Engine.KEY_FEATURE_NOT_INSTALLED) }
    }

    fun speak(
        text: String,
        language: TargetLanguage,
        voiceGender: TutorVoiceGender = TutorVoiceGender.FEMALE,
        ageGroup: TutorAgeGroup = TutorAgeGroup.YOUNG,
        slow: Boolean = false,
        environment: StudyEnvironment = StudyEnvironment.MINIMAL,
        voiceStyle: TutorVoiceStyle = LocalPrefsManager.voiceStyle.value
    ) {
        val cleaned = cleanTextForNaturalSpeech(text)
        if (cleaned.isBlank()) return

        stopSpeaking()
        if (isLocalTtsAvailable(language)) {
            _isSpeaking.value = true
            _speechPlaybackActive.value = false
            _spokenCharProgress.value = 0f
            speakWithLocalTts(cleaned, language, voiceGender, ageGroup, slow)
            return
        }

        activeSpeechJob = scope.launch {
            _isSpeaking.value = true
            _speechPlaybackActive.value = false
            _spokenCharProgress.value = 0f
            val playedNeural = tryPlayGeminiTts(
                text = cleaned,
                language = language,
                voiceGender = voiceGender,
                slow = slow,
                environment = environment,
                voiceStyle = voiceStyle
            )
            if (playedNeural) {
                _speechPlaybackActive.value = false
                _spokenCharProgress.value = 1f
                _isSpeaking.value = false
            } else {
                speakWithLocalTts(cleaned, language, voiceGender, ageGroup, slow)
            }
        }
    }

    private val ttsHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(3, TimeUnit.SECONDS)
            .readTimeout(4, TimeUnit.SECONDS)
            .writeTimeout(3, TimeUnit.SECONDS)
            .build()
    }

    private suspend fun tryPlayGeminiTts(
        text: String,
        language: TargetLanguage,
        voiceGender: TutorVoiceGender,
        slow: Boolean,
        environment: StudyEnvironment,
        voiceStyle: TutorVoiceStyle
    ): Boolean {
        val apiKey = LocalPrefsManager.getUserGeminiApiKey().trim()
        if (apiKey.isBlank()) return false

        return withContext(Dispatchers.IO) {
            try {
                val aiVoiceName = when (voiceGender) {
                    TutorVoiceGender.MALE -> environment.geminiVoiceMale
                    TutorVoiceGender.FEMALE -> environment.geminiVoiceFemale
                    TutorVoiceGender.NEUTRAL -> environment.geminiVoiceFemale
                }
                val prompt = when {
                    slow -> "Speak slowly, warmly, and very clearly for a beginner learner: $text"
                    voiceStyle == TutorVoiceStyle.STORYTELLER_LISKA ->
                        "Say this aloud in a warm, relaxed, slightly whimsical storyteller voice with gentle pauses: $text"
                    else -> "Say this aloud in a friendly, completely natural everyday voice: $text"
                }

                val payload = JSONObject().apply {
                    put(
                        "contents",
                        JSONArray().put(
                            JSONObject().put(
                                "parts",
                                JSONArray().put(JSONObject().put("text", prompt))
                            )
                        )
                    )
                    put(
                        "generationConfig",
                        JSONObject().apply {
                            put("responseModalities", JSONArray().put("AUDIO"))
                            put(
                                "speechConfig",
                                JSONObject().put(
                                    "voiceConfig",
                                    JSONObject().put(
                                        "prebuiltVoiceConfig",
                                        JSONObject().put("voiceName", aiVoiceName)
                                    )
                                )
                            )
                        }
                    )
                }.toString()

                val pcmBytes = withTimeout(3500L) {
                    val req = Request.Builder()
                        .url("https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash-preview-tts:generateContent")
                        .addHeader("x-goog-api-key", apiKey)
                        .post(payload.toRequestBody("application/json; charset=utf-8".toMediaType()))
                        .build()

                    ttsHttpClient.newCall(req).execute().use { resp ->
                        if (!resp.isSuccessful) return@withTimeout null
                        val body = resp.body?.string().orEmpty()
                        val root = JSONObject(body)
                        val parts = root.optJSONArray("candidates")
                            ?.optJSONObject(0)
                            ?.optJSONObject("content")
                            ?.optJSONArray("parts")
                        var b64: String? = null
                        if (parts != null) {
                            for (i in 0 until parts.length()) {
                                val data = parts.optJSONObject(i)
                                    ?.optJSONObject("inlineData")
                                    ?.optString("data")
                                if (!data.isNullOrBlank()) {
                                    b64 = data
                                    break
                                }
                            }
                        }
                        if (b64.isNullOrBlank()) null else Base64.decode(b64, Base64.DEFAULT)
                    }
                }

                if (pcmBytes == null || pcmBytes.isEmpty()) {
                    false
                } else {
                    playRawPcm24kMono(pcmBytes)
                    true
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w("SpeechMgr", "Gemini TTS unavailable (${language.code}), falling back to device TTS: ${e.message}")
                false
            }
        }
    }

    private suspend fun playRawPcm24kMono(pcmBytes: ByteArray) {
        val sampleRate = 24000
        val minBuf = AudioTrack.getMinBufferSize(
            sampleRate,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        ).coerceAtLeast(pcmBytes.size.coerceAtMost(16384))

        val track = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .build()
            )
            .setAudioFormat(
                AudioFormat.Builder()
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setSampleRate(sampleRate)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build()
            )
            .setBufferSizeInBytes(minBuf)
            .setTransferMode(AudioTrack.MODE_STREAM)
            .build()

        activeAudioTrack = track
        val approxTotalMs = ((pcmBytes.size / 2L) * 1000L / sampleRate).coerceIn(450L, 14_000L)
        val progressTicker = scope.launch {
            val startedAt = System.currentTimeMillis()
            while (true) {
                val p = ((System.currentTimeMillis() - startedAt).toFloat() / approxTotalMs.toFloat()).coerceIn(0.04f, 1f)
                _spokenCharProgress.value = p
                if (p >= 1f) break
                delay(45L)
            }
        }
        try {
            track.play()
            _speechPlaybackActive.value = true
            _spokenCharProgress.value = 0.04f
            val writeStart = System.currentTimeMillis()
            var offset = 0
            val chunkSize = 4096
            while (offset < pcmBytes.size) {
                val len = (pcmBytes.size - offset).coerceAtMost(chunkSize)
                val written = track.write(pcmBytes, offset, len)
                if (written <= 0) break
                offset += written
            }
            val elapsed = System.currentTimeMillis() - writeStart
            val remaining = (approxTotalMs - elapsed).coerceAtLeast(0L)
            if (remaining > 0L) delay(remaining)
        } finally {
            progressTicker.cancel()
            _speechPlaybackActive.value = false
            _spokenCharProgress.value = 1f
            runCatching { track.stop() }
            runCatching { track.release() }
            if (activeAudioTrack === track) activeAudioTrack = null
        }
    }

    private fun speakWithLocalTts(
        cleaned: String,
        language: TargetLanguage,
        voiceGender: TutorVoiceGender,
        ageGroup: TutorAgeGroup,
        slow: Boolean
    ) {
        if (!ttsReady) {
            _speechPlaybackActive.value = false
            _spokenCharProgress.value = 1f
            _isSpeaking.value = false
            return
        }
        val engine = tts ?: run {
            _speechPlaybackActive.value = false
            _spokenCharProgress.value = 1f
            _isSpeaking.value = false
            return
        }
        configureVoiceForLanguage(language, voiceGender)

        val naturalPitch = when (voiceGender) {
            TutorVoiceGender.FEMALE -> if (ageGroup == TutorAgeGroup.YOUNG) 1.03f else 1.0f
            TutorVoiceGender.MALE -> if (ageGroup == TutorAgeGroup.WISE) 0.94f else 0.97f
            TutorVoiceGender.NEUTRAL -> 1.0f
        }
        val baseRate = when (ageGroup) {
            TutorAgeGroup.YOUNG -> 1.01f
            TutorAgeGroup.ADULT -> 0.96f
            TutorAgeGroup.WISE -> 0.91f
        }

        pendingLocalSpeakDurationMs = (cleaned.length * if (slow) 88L else 58L).coerceIn(850L, 12_000L)
        engine.setPitch(naturalPitch)
        engine.setSpeechRate(if (slow) 0.72f else baseRate)
        _isSpeaking.value = true
        engine.speak(cleaned, TextToSpeech.QUEUE_FLUSH, null, "linguicore_${System.currentTimeMillis()}")
    }

    fun stopSpeaking() {
        activeSpeechJob?.cancel()
        activeSpeechJob = null
        localCharProgressJob?.cancel()
        localCharProgressJob = null
        runCatching { activeAudioTrack?.stop() }
        runCatching { activeAudioTrack?.release() }
        activeAudioTrack = null
        runCatching { tts?.stop() }
        _speechPlaybackActive.value = false
        _spokenCharProgress.value = 1f
        _isSpeaking.value = false
    }

    fun buildRecognizerIntent(
        language: TargetLanguage,
        extendedPause: Boolean = false
    ): Intent {
        return Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, language.bcp47Tag)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, language.bcp47Tag)
            putExtra(RecognizerIntent.EXTRA_ONLY_RETURN_LANGUAGE_PREFERENCE, false)
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
            putExtra(RecognizerIntent.EXTRA_PROMPT, "Vyslov výraz (${language.czechName})")
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 3)
            if (extendedPause) {
                putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_COMPLETE_SILENCE_LENGTH_MILLIS, 2800L)
                putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_POSSIBLY_COMPLETE_SILENCE_LENGTH_MILLIS, 2200L)
                putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_MINIMUM_LENGTH_MILLIS, 4500L)
            }
        }
    }

    fun buildVoiceInputSettingsIntent(): Intent =
        Intent(Settings.ACTION_VOICE_INPUT_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

    fun buildInstallTtsDataIntent(): Intent =
        Intent(TextToSpeech.Engine.ACTION_INSTALL_TTS_DATA).apply {
            tts?.defaultEngine?.takeIf { it.isNotBlank() }?.let { setPackage(it) }
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }

    fun buildTtsSettingsIntent(): Intent =
        Intent("com.android.settings.TTS_SETTINGS").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

    fun buildDeviceSettingsFallbackIntent(): Intent =
        Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

    private fun startFirstResolvableActivity(callerContext: Context, candidates: List<Intent>): Boolean {
        val pm = callerContext.packageManager
        for (intent in candidates) {
            val prepared = Intent(intent).apply {
                if (callerContext !is Activity) {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                } else {
                    flags = flags and Intent.FLAG_ACTIVITY_NEW_TASK.inv()
                }
            }
            if (prepared.resolveActivity(pm) != null) {
                val launched = runCatching {
                    callerContext.startActivity(prepared)
                }.isSuccess
                if (launched) return true
            }
        }
        return false
    }

    fun openTtsLanguagePackInstaller(callerContext: Context): Boolean {
        val enginePkg = tts?.defaultEngine?.takeIf { it.isNotBlank() }
        val candidates = buildList {
            if (enginePkg != null) {
                add(Intent(TextToSpeech.Engine.ACTION_INSTALL_TTS_DATA).setPackage(enginePkg))
            }
            add(Intent(TextToSpeech.Engine.ACTION_INSTALL_TTS_DATA).setPackage("com.google.android.tts"))
            add(Intent(TextToSpeech.Engine.ACTION_INSTALL_TTS_DATA))
            add(Intent("com.android.settings.TTS_SETTINGS"))
            add(Intent(Settings.ACTION_VOICE_INPUT_SETTINGS))
            add(Intent(Settings.ACTION_SETTINGS))
        }
        return startFirstResolvableActivity(callerContext, candidates)
    }

    fun openSpeechRecognitionSettings(callerContext: Context): Boolean {
        val candidates = buildList {
            add(Intent(Settings.ACTION_VOICE_INPUT_SETTINGS))
            callerContext.packageManager.getLaunchIntentForPackage("com.google.android.tts")?.let { add(it) }
            add(Intent("com.android.settings.TTS_SETTINGS"))
            add(Intent(Settings.ACTION_SETTINGS))
        }
        return startFirstResolvableActivity(callerContext, candidates)
    }

    fun triggerSpeechPackDownload(
        callerContext: Context,
        language: TargetLanguage,
        onStatusMessage: (String) -> Unit
    ) {
        val hasOnDevice = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
            SpeechRecognizer.isOnDeviceRecognitionAvailable(context)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE && hasOnDevice) {
            val rec = runCatching { SpeechRecognizer.createOnDeviceSpeechRecognizer(context) }.getOrNull()
            if (rec != null) {
                onStatusMessage("Vyhledávám balíček ${language.czechName} ke stažení...")
                runCatching {
                    rec.triggerModelDownload(
                        buildRecognizerIntent(language),
                        context.mainExecutor,
                        object : ModelDownloadListener {
                            override fun onProgress(completedPercent: Int) {
                                if (completedPercent in 1..99) {
                                    onStatusMessage("Stahování balíčku (${language.czechName}): $completedPercent %")
                                }
                            }

                            override fun onSuccess() {
                                runCatching { rec.destroy() }
                                onStatusMessage("Hlasový balíček pro jazyk ${language.czechName} byl stažen!")
                            }

                            override fun onScheduled() {
                                runCatching { rec.destroy() }
                                onStatusMessage("Stahování balíčku ${language.czechName} bylo zařazeno na pozadí.")
                            }

                            override fun onError(error: Int) {
                                runCatching { rec.destroy() }
                                openSpeechRecognitionSettings(callerContext)
                                onStatusMessage("Automatické stažení nešlo spustit (kód $error). Otevřel jsem systémové nastavení hlasu.")
                            }
                        }
                    )
                }.onFailure {
                    runCatching { rec.destroy() }
                    openSpeechRecognitionSettings(callerContext)
                    onStatusMessage("Otevřeno systémové nastavení pro ruční stažení balíčku ${language.czechName}.")
                }
                return
            }
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && hasOnDevice) {
            val rec = runCatching { SpeechRecognizer.createOnDeviceSpeechRecognizer(context) }.getOrNull()
            if (rec != null) {
                val triggered = runCatching {
                    rec.triggerModelDownload(buildRecognizerIntent(language))
                }.isSuccess
                scope.launch {
                    delay(2000L)
                    runCatching { rec.destroy() }
                }
                if (triggered) {
                    onStatusMessage("Systémové stažení jazykového balíčku (${language.czechName}) bylo spuštěno.")
                    return
                }
            }
        }

        val opened = openSpeechRecognitionSettings(callerContext)
        onStatusMessage(
            if (opened) {
                "Otevřeno nastavení hlasového vstupu — vyber jazyk ${language.czechName}."
            } else {
                "V tomto zařízení chybí systémová služba rozpoznávání řeči (např. Google Speech Services)."
            }
        )
    }

    private suspend fun queryBroadcastSupportedSpeechLanguages(): List<String> =
        withTimeoutOrNull(1200L) {
            suspendCancellableCoroutine { cont ->
                val detailsIntent = Intent(RecognizerIntent.ACTION_GET_LANGUAGE_DETAILS)
                val receiver = object : BroadcastReceiver() {
                    override fun onReceive(ctx: Context?, intent: Intent?) {
                        val extras = getResultExtras(true)
                        val supported = extras?.getStringArrayList(RecognizerIntent.EXTRA_SUPPORTED_LANGUAGES).orEmpty()
                        val pref = extras?.getString(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE)
                        val combined = (supported + listOfNotNull(pref)).distinct()
                        if (cont.isActive) cont.resume(combined)
                    }
                }
                runCatching {
                    context.sendOrderedBroadcast(
                        detailsIntent,
                        null,
                        receiver,
                        null,
                        Activity.RESULT_OK,
                        null,
                        null
                    )
                }.onFailure {
                    if (cont.isActive) cont.resume(emptyList())
                }
            }
        }.orEmpty()

    private fun languageTagMatches(candidateTag: String, language: TargetLanguage, locale: Locale): Boolean {
        val normalized = candidateTag.replace('_', '-').lowercase().trim()
        val langTagLower = language.bcp47Tag.lowercase()
        val langShortLower = locale.language.lowercase()
        return normalized == langTagLower ||
            normalized.startsWith("$langShortLower-") ||
            normalized == langShortLower
    }

    suspend fun checkLanguagePackStatusSuspend(language: TargetLanguage): LanguagePackStatus =
        withContext(Dispatchers.Main) {
            // Wait briefly if TTS engine is still initializing
            if (!ttsInitCompleted.value) {
                var waited = 0L
                while (!ttsInitCompleted.value && waited < 1200L) {
                    delay(100L)
                    waited += 100L
                }
            }

            val locale = Locale.forLanguageTag(language.bcp47Tag)
            val engine = tts
            var voicesList = runCatching { engine?.voices }.getOrNull().orEmpty()
            if (ttsReady && engine != null && voicesList.isEmpty()) {
                delay(200L)
                voicesList = runCatching { engine.voices }.getOrNull().orEmpty()
            }

            val (ttsInstalled, ttsDetail) = if (!ttsReady || engine == null) {
                false to "Hlasový výstup (TTS) není v zařízení inicializován"
            } else {
                val availability = runCatching { engine.isLanguageAvailable(locale) }
                    .getOrDefault(TextToSpeech.LANG_MISSING_DATA)
                val matchingVoices = voicesList.filter { v ->
                    v.locale?.language.equals(locale.language, ignoreCase = true)
                }
                val installedVoiceCount = matchingVoices.count { v ->
                    !v.features.contains(TextToSpeech.Engine.KEY_FEATURE_NOT_INSTALLED)
                }
                val baseOk = availability >= TextToSpeech.LANG_AVAILABLE
                val ok = when {
                    matchingVoices.isNotEmpty() -> baseOk && installedVoiceCount > 0
                    else -> baseOk
                }
                val detail = when {
                    ok -> "Připraveno (${if (installedVoiceCount > 0) "$installedVoiceCount hlasů" else "systémový hlas"})"
                    availability == TextToSpeech.LANG_NOT_SUPPORTED -> "Jazyk není aktuálním TTS enginem podporován"
                    else -> "Hlasová data pro ${language.czechName} nejsou stažena"
                }
                ok to detail
            }

            val hasStandard = SpeechRecognizer.isRecognitionAvailable(context)
            val hasOnDevice = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
                SpeechRecognizer.isOnDeviceRecognitionAvailable(context)

            var sttInstalled = false
            var sttCanDownload = false
            var sttDetail = "Rozpoznávání řeči není v zařízení dostupné"

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && hasOnDevice) {
                val supportResult = withTimeoutOrNull(2000L) {
                    suspendCancellableCoroutine<RecognitionSupport?> { cont ->
                        val checkRec = runCatching { SpeechRecognizer.createOnDeviceSpeechRecognizer(context) }.getOrNull()
                        if (checkRec == null) {
                            if (cont.isActive) cont.resume(null)
                            return@suspendCancellableCoroutine
                        }
                        var done = false
                        cont.invokeOnCancellation {
                            runCatching { checkRec.destroy() }
                        }
                        runCatching {
                            checkRec.checkRecognitionSupport(
                                buildRecognizerIntent(language),
                                context.mainExecutor,
                                object : RecognitionSupportCallback {
                                    override fun onSupportResult(recognitionSupport: RecognitionSupport) {
                                        if (done) return
                                        done = true
                                        runCatching { checkRec.destroy() }
                                        if (cont.isActive) cont.resume(recognitionSupport)
                                    }

                                    override fun onError(error: Int) {
                                        if (done) return
                                        done = true
                                        runCatching { checkRec.destroy() }
                                        if (cont.isActive) cont.resume(null)
                                    }
                                }
                            )
                        }.onFailure {
                            if (!done) {
                                done = true
                                runCatching { checkRec.destroy() }
                                if (cont.isActive) cont.resume(null)
                            }
                        }
                    }
                }

                if (supportResult != null) {
                    val installedMatch = supportResult.installedOnDeviceLanguages.any {
                        languageTagMatches(it, language, locale)
                    }
                    if (installedMatch) {
                        onDeviceInstalledLangCodes.add(language.code)
                    }
                    val pendingMatch = supportResult.pendingOnDeviceLanguages.any {
                        languageTagMatches(it, language, locale)
                    }
                    val onlineMatch = supportResult.onlineLanguages.any {
                        languageTagMatches(it, language, locale)
                    }
                    val supportedMatch = supportResult.supportedOnDeviceLanguages.any {
                        languageTagMatches(it, language, locale)
                    }
                    sttInstalled = installedMatch || (onlineMatch && hasStandard)
                    sttCanDownload = !installedMatch && supportedMatch
                    sttDetail = when {
                        installedMatch -> "Offline balíček v zařízení stažen"
                        pendingMatch -> "Jazykový balíček se právě stahuje..."
                        supportedMatch -> "Balíček je k dispozici ke stažení do zařízení"
                        onlineMatch -> "Dostupné přes síť (offline balíček chybí)"
                        else -> "Pro ${language.czechName} balíček v zařízení chybí"
                    }
                }
            }

            if (!sttInstalled && !sttCanDownload && (hasStandard || hasOnDevice)) {
                val broadcastLangs = queryBroadcastSupportedSpeechLanguages()
                if (broadcastLangs.isNotEmpty()) {
                    val matched = broadcastLangs.any { languageTagMatches(it, language, locale) }
                    sttInstalled = matched
                    sttDetail = if (matched) {
                        "Systémové rozpoznávání podporuje ${language.czechName}"
                    } else {
                        "Rozpoznávač řeči v zařízení nemá jazyk ${language.czechName}"
                    }
                } else if (hasStandard) {
                    sttInstalled = true
                    sttDetail = "Dostupné přes systémovou službu řeči"
                }
            }

            val missingParts = mutableListOf<String>()
            if (!ttsInstalled) missingParts.add("hlasová výslovnost (TTS)")
            if (!sttInstalled) missingParts.add("rozpoznávání mluvené řeči")
            val summary = if (missingParts.isEmpty()) {
                "Jazykový balíček pro jazyk ${language.czechName} je připraven."
            } else {
                "Pro jazyk ${language.czechName} v zařízení chybí: ${missingParts.joinToString(" a ")}. Stáhni si jazyková data v systému, aby fungovalo mluvení i offline poslech."
            }

            LanguagePackStatus(
                language = language,
                ttsInstalled = ttsInstalled,
                sttInstalled = sttInstalled,
                summaryCs = summary,
                ttsDetailCs = ttsDetail,
                sttDetailCs = sttDetail,
                sttCanDownloadOnDevice = sttCanDownload
            )
        }

    fun checkLanguagePackStatus(
        language: TargetLanguage,
        onResult: (LanguagePackStatus) -> Unit
    ) {
        scope.launch {
            onResult(checkLanguagePackStatusSuspend(language))
        }
    }

    fun checkAllLanguagePacks(
        onResult: (List<LanguagePackStatus>) -> Unit
    ) {
        scope.launch {
            val all = TargetLanguage.entries.map { lang ->
                checkLanguagePackStatusSuspend(lang)
            }
            onResult(all)
        }
    }

    fun consumeSystemSpeechDialogFlag() {
        _needsSystemSpeechDialog.value = false
    }

    fun clearSpeechError() {
        _speechError.value = null
    }

    fun submitExternalSpeechResult(text: String) {
        _speechError.value = null
        _isListening.value = false
        _recognizedText.value = text
    }

    fun reportExternalSpeechError(message: String) {
        _isListening.value = false
        _speechError.value = message
    }

    fun startListening(
        language: TargetLanguage,
        silenceErrorOnNoMatch: Boolean = false,
        extendedPause: Boolean = false,
        onNoInputRetry: (() -> Unit)? = null,
        onResult: (String) -> Unit
    ) {
        _speechError.value = null
        _recognizedText.value = null
        _needsSystemSpeechDialog.value = false

        val hasStandard = SpeechRecognizer.isRecognitionAvailable(context)
        val hasOnDevice = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
            SpeechRecognizer.isOnDeviceRecognitionAvailable(context)

        if (!hasStandard && !hasOnDevice) {
            _needsSystemSpeechDialog.value = true
            _speechError.value = "Rozpoznávání řeči (${language.czechName}) není v telefonu nainstalované — odpověď můžeš napsat níže nebo si stáhnout balíček v Nastavení hlasu."
            return
        }

        val preferOnDeviceFirst = hasOnDevice && onDeviceInstalledLangCodes.contains(language.code)
        val allowOtherEngineRetry = if (preferOnDeviceFirst) hasStandard else hasOnDevice

        activeListeningJob?.cancel()
        val hadActiveRecognizer = speechRecognizer != null
        runCatching { speechRecognizer?.cancel() }
        runCatching { speechRecognizer?.destroy() }
        speechRecognizer = null

        activeListeningJob = scope.launch {
            if (hadActiveRecognizer) {
                delay(140L)
            }
            startRecognizerInternal(
                language = language,
                preferOnDevice = preferOnDeviceFirst,
                allowOtherEngineRetry = allowOtherEngineRetry,
                allowBusyRetry = true,
                silenceErrorOnNoMatch = silenceErrorOnNoMatch,
                extendedPause = extendedPause,
                onNoInputRetry = onNoInputRetry,
                onResult = onResult
            )
        }
    }

    private fun startRecognizerInternal(
        language: TargetLanguage,
        preferOnDevice: Boolean,
        allowOtherEngineRetry: Boolean,
        allowBusyRetry: Boolean,
        silenceErrorOnNoMatch: Boolean,
        extendedPause: Boolean,
        onNoInputRetry: (() -> Unit)?,
        onResult: (String) -> Unit
    ) {
        runCatching { speechRecognizer?.destroy() }
        speechRecognizer = null

        val recognizer = try {
            if (preferOnDevice && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                SpeechRecognizer.createOnDeviceSpeechRecognizer(context)
            } else {
                SpeechRecognizer.createSpeechRecognizer(context)
            }
        } catch (e: Exception) {
            Log.w("SpeechMgr", "createSpeechRecognizer failed (preferOnDevice=$preferOnDevice)", e)
            if (allowOtherEngineRetry) {
                startRecognizerInternal(
                    language = language,
                    preferOnDevice = !preferOnDevice,
                    allowOtherEngineRetry = false,
                    allowBusyRetry = allowBusyRetry,
                    silenceErrorOnNoMatch = silenceErrorOnNoMatch,
                    extendedPause = extendedPause,
                    onNoInputRetry = onNoInputRetry,
                    onResult = onResult
                )
                return
            }
            _isListening.value = false
            _needsSystemSpeechDialog.value = true
            _speechError.value = "Hlasový vstup teď není dostupný — můžeš psát níže nebo otevřít Nastavení hlasu."
            return
        }

        speechRecognizer = recognizer.apply {
            setRecognitionListener(object : RecognitionListener {
                override fun onReadyForSpeech(params: Bundle?) {
                    _isListening.value = true
                }
                override fun onBeginningOfSpeech() {}
                override fun onRmsChanged(rmsdB: Float) {}
                override fun onBufferReceived(buffer: ByteArray?) {}
                override fun onEndOfSpeech() {
                    _isListening.value = false
                }
                override fun onError(error: Int) {
                    _isListening.value = false
                    val isLanguageError = (error == 12 || error == 13)
                    val isNetworkOrServerError = (
                        error == 11 ||
                            error == SpeechRecognizer.ERROR_SERVER ||
                            error == SpeechRecognizer.ERROR_NETWORK ||
                            error == SpeechRecognizer.ERROR_NETWORK_TIMEOUT
                        )
                    val isTransientBusyOrClient = (
                        error == SpeechRecognizer.ERROR_CLIENT ||
                            error == SpeechRecognizer.ERROR_RECOGNIZER_BUSY ||
                            error == 14
                        )

                    if ((isLanguageError || isNetworkOrServerError || isTransientBusyOrClient) && allowOtherEngineRetry) {
                        Log.w("SpeechMgr", "Recognizer error $error (onDevice=$preferOnDevice), switching engine")
                        activeListeningJob?.cancel()
                        activeListeningJob = scope.launch {
                            delay(160L)
                            startRecognizerInternal(
                                language = language,
                                preferOnDevice = !preferOnDevice,
                                allowOtherEngineRetry = false,
                                allowBusyRetry = allowBusyRetry,
                                silenceErrorOnNoMatch = silenceErrorOnNoMatch,
                                extendedPause = extendedPause,
                                onNoInputRetry = onNoInputRetry,
                                onResult = onResult
                            )
                        }
                        return
                    }

                    if (isTransientBusyOrClient && allowBusyRetry) {
                        Log.w("SpeechMgr", "Transient speech error $error, retrying after cooldown")
                        activeListeningJob?.cancel()
                        activeListeningJob = scope.launch {
                            delay(280L)
                            startRecognizerInternal(
                                language = language,
                                preferOnDevice = preferOnDevice,
                                allowOtherEngineRetry = false,
                                allowBusyRetry = false,
                                silenceErrorOnNoMatch = silenceErrorOnNoMatch,
                                extendedPause = extendedPause,
                                onNoInputRetry = onNoInputRetry,
                                onResult = onResult
                            )
                        }
                        return
                    }

                    if (silenceErrorOnNoMatch &&
                        (error == SpeechRecognizer.ERROR_NO_MATCH ||
                            error == SpeechRecognizer.ERROR_SPEECH_TIMEOUT ||
                            isTransientBusyOrClient)
                    ) {
                        onNoInputRetry?.invoke()
                        return
                    }

                    if (isLanguageError) {
                        _needsSystemSpeechDialog.value = true
                        _speechError.value = "Rozpoznávání hlasu (${language.czechName}) nemá v telefonu stažený jazykový balíček — můžeš ho stáhnout v Nastavení hlasu nebo napsat odpověď níže."
                        return
                    }

                    _speechError.value = when (error) {
                        SpeechRecognizer.ERROR_NO_MATCH -> "Nerozuměl jsem, zkus to znovu zřetelněji nebo napiš níže."
                        SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "Nebyl zachycen žádný hlas."
                        SpeechRecognizer.ERROR_AUDIO -> "Chyba záznamu mikrofonu — odpověď můžeš napsat níže."
                        SpeechRecognizer.ERROR_CLIENT, SpeechRecognizer.ERROR_RECOGNIZER_BUSY ->
                            "Hlasový vstup byl zaneprázdněn — zkus klepnout na mikrofon znovu nebo napiš odpověď níže."
                        SpeechRecognizer.ERROR_NETWORK, SpeechRecognizer.ERROR_NETWORK_TIMEOUT, 11 ->
                            "Online rozpoznávání řeči teď není dostupné — zkus to znovu nebo napiš odpověď níže."
                        SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS ->
                            "Chybí oprávnění pro mikrofon."
                        else -> "Rozpoznávání řeči bylo přerušeno (kód $error) — odpověď můžeš napsat níže."
                    }
                }
                override fun onResults(results: Bundle?) {
                    _isListening.value = false
                    val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    val best = matches?.firstOrNull().orEmpty()
                    _recognizedText.value = best
                    if (best.isNotBlank()) {
                        onResult(best)
                    } else if (silenceErrorOnNoMatch) {
                        onNoInputRetry?.invoke()
                    }
                }
                override fun onPartialResults(partialResults: Bundle?) {
                    val partial = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull()
                    if (!partial.isNullOrBlank()) {
                        _recognizedText.value = partial
                    }
                }
                override fun onEvent(eventType: Int, params: Bundle?) {}
            })
        }

        val intent = buildRecognizerIntent(language, extendedPause = extendedPause).apply {
            if (preferOnDevice) {
                putExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE, true)
            }
        }
        try {
            recognizer.startListening(intent)
        } catch (e: Exception) {
            _isListening.value = false
            _needsSystemSpeechDialog.value = true
            _speechError.value = "Nepodařilo se spustit mikrofon: ${e.localizedMessage}"
        }
    }

    fun stopListening() {
        activeListeningJob?.cancel()
        activeListeningJob = null
        runCatching { speechRecognizer?.stopListening() }
        _isListening.value = false
    }

    fun playEffect(effect: SoundEffect, enabled: Boolean) {
        if (!enabled) return
        scope.launch(Dispatchers.Default) {
            try {
                val tone = ToneGenerator(AudioManager.STREAM_MUSIC, 65)
                when (effect) {
                    SoundEffect.SUCCESS -> tone.startTone(ToneGenerator.TONE_PROP_ACK, 120)
                    SoundEffect.ERROR_BOING -> tone.startTone(ToneGenerator.TONE_PROP_NACK, 240)
                    SoundEffect.LEVEL_UP -> {
                        tone.startTone(ToneGenerator.TONE_DTMF_1, 90)
                        delay(95)
                        tone.startTone(ToneGenerator.TONE_DTMF_5, 90)
                        delay(95)
                        tone.startTone(ToneGenerator.TONE_DTMF_9, 180)
                    }
                }
                delay(400)
                tone.release()
            } catch (e: Exception) {
                Log.w("SoundEffect", "Tone playback skipped: ${e.message}")
            }
        }
    }

    fun playCharacterActionSound(actionCode: String, enabled: Boolean) {
        if (!enabled) return
        scope.launch(Dispatchers.Default) {
            try {
                val tone = ToneGenerator(AudioManager.STREAM_MUSIC, 45)
                when (actionCode) {
                    "MAGIC", "BUTTERFLY", "GIGGLE" -> {
                        tone.startTone(ToneGenerator.TONE_DTMF_9, 70)
                        delay(75)
                        tone.startTone(ToneGenerator.TONE_DTMF_D, 90)
                    }
                    "SPIT", "REV", "WINK" -> {
                        tone.startTone(ToneGenerator.TONE_SUP_PIP, 60)
                        delay(70)
                        tone.startTone(ToneGenerator.TONE_PROP_BEEP, 85)
                    }
                    "GUITAR", "ROCKON" -> {
                        tone.startTone(ToneGenerator.TONE_DTMF_3, 75)
                        delay(70)
                        tone.startTone(ToneGenerator.TONE_DTMF_6, 110)
                    }
                    "SCAN", "WARP" -> tone.startTone(ToneGenerator.TONE_SUP_RINGTONE, 140)
                    else -> tone.startTone(ToneGenerator.TONE_PROP_ACK, 80)
                }
                delay(280)
                tone.release()
            } catch (e: Exception) {
                Log.w("SoundEffect", "Action tone skipped: ${e.message}")
            }
        }
    }

    fun release() {
        stopSpeaking()
        tts?.shutdown()
        tts = null
        runCatching { speechRecognizer?.destroy() }
        speechRecognizer = null
        scope.cancel()
    }
}
