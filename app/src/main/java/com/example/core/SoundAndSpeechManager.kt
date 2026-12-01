package com.example.core

import android.content.Context
import android.content.Intent
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.util.Log
import com.example.data.model.TargetLanguage
import com.example.data.model.TutorAgeGroup
import com.example.data.model.TutorVoiceGender
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.Locale

enum class SoundEffect {
    SUCCESS,
    ERROR_BOING,
    EXPLOSION,
    CRACK,
    MUSHROOM_POP,
    LEVEL_UP
}

class SoundAndSpeechManager(private val context: Context) {

    private var tts: TextToSpeech? = null
    private var ttsReady = false
    private val scope = CoroutineScope(Dispatchers.Main)

    private var speechRecognizer: SpeechRecognizer? = null
    private val _isListening = MutableStateFlow(false)
    val isListening: StateFlow<Boolean> = _isListening.asStateFlow()

    private val _recognizedText = MutableStateFlow<String?>(null)
    val recognizedText: StateFlow<String?> = _recognizedText.asStateFlow()

    private val _speechError = MutableStateFlow<String?>(null)
    val speechError: StateFlow<String?> = _speechError.asStateFlow()

    init {
        tts = TextToSpeech(context.applicationContext) { status ->
            ttsReady = (status == TextToSpeech.SUCCESS)
            if (ttsReady) {
                tts?.language = Locale.US
            }
        }
    }

    fun speak(
        text: String,
        language: TargetLanguage,
        voiceGender: TutorVoiceGender = TutorVoiceGender.FEMALE,
        ageGroup: TutorAgeGroup = TutorAgeGroup.ADULT,
        slow: Boolean = false
    ) {
        if (!ttsReady || text.isBlank()) return
        val engine = tts ?: return
        val locale = Locale.forLanguageTag(language.bcp47Tag)
        val res = engine.setLanguage(locale)
        if (res == TextToSpeech.LANG_MISSING_DATA || res == TextToSpeech.LANG_NOT_SUPPORTED) {
            Log.w("SpeechMgr", "TTS language not fully supported: ${language.bcp47Tag}")
        }

        val genderPitch = when (voiceGender) {
            TutorVoiceGender.FEMALE -> 1.15f
            TutorVoiceGender.MALE -> 0.82f
            TutorVoiceGender.NEUTRAL -> 1.0f
        }
        val agePitchOffset = when (ageGroup) {
            TutorAgeGroup.YOUNG -> 0.08f
            TutorAgeGroup.ADULT -> 0.0f
            TutorAgeGroup.WISE -> -0.08f
        }
        val baseRate = when (ageGroup) {
            TutorAgeGroup.YOUNG -> 1.04f
            TutorAgeGroup.ADULT -> 0.96f
            TutorAgeGroup.WISE -> 0.88f
        }

        engine.setPitch((genderPitch + agePitchOffset).coerceIn(0.65f, 1.45f))
        engine.setSpeechRate(if (slow) 0.68f else baseRate)
        engine.speak(text, TextToSpeech.QUEUE_FLUSH, null, "slovicko_${System.currentTimeMillis()}")
    }

    fun startListening(
        language: TargetLanguage,
        onResult: (String) -> Unit
    ) {
        _speechError.value = null
        _recognizedText.value = null

        if (!SpeechRecognizer.isRecognitionAvailable(context)) {
            _speechError.value = "Rozpoznávání řeči není na tomto zařízení dostupné."
            return
        }

        speechRecognizer?.destroy()
        speechRecognizer = SpeechRecognizer.createSpeechRecognizer(context).apply {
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
                    _speechError.value = when (error) {
                        SpeechRecognizer.ERROR_NO_MATCH -> "Nerozuměl jsem, zkus to prosím znovu zřetelněji."
                        SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "Nebyl zachycen žádný hlas."
                        SpeechRecognizer.ERROR_AUDIO -> "Chyba mikrofonu."
                        else -> "Rozpoznávání řeči bylo přerušeno (kód $error)."
                    }
                }
                override fun onResults(results: Bundle?) {
                    _isListening.value = false
                    val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    val best = matches?.firstOrNull().orEmpty()
                    _recognizedText.value = best
                    if (best.isNotBlank()) {
                        onResult(best)
                    }
                }
                override fun onPartialResults(partialResults: Bundle?) {}
                override fun onEvent(eventType: Int, params: Bundle?) {}
            })
        }

        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, language.bcp47Tag)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, language.bcp47Tag)
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
        }
        try {
            speechRecognizer?.startListening(intent)
        } catch (e: Exception) {
            _isListening.value = false
            _speechError.value = "Nepodařilo se spustit mikrofon: ${e.localizedMessage}"
        }
    }

    fun stopListening() {
        speechRecognizer?.stopListening()
        _isListening.value = false
    }

    fun playEffect(effect: SoundEffect, enabled: Boolean) {
        if (!enabled) return
        scope.launch(Dispatchers.Default) {
            try {
                val tone = ToneGenerator(AudioManager.STREAM_MUSIC, 70)
                when (effect) {
                    SoundEffect.SUCCESS -> {
                        tone.startTone(ToneGenerator.TONE_PROP_ACK, 120)
                    }
                    SoundEffect.ERROR_BOING -> {
                        tone.startTone(ToneGenerator.TONE_PROP_NACK, 240)
                    }
                    SoundEffect.EXPLOSION -> {
                        tone.startTone(ToneGenerator.TONE_CDMA_ABBR_ALERT, 320)
                    }
                    SoundEffect.CRACK -> {
                        tone.startTone(ToneGenerator.TONE_SUP_PIP, 90)
                        delay(80)
                        tone.startTone(ToneGenerator.TONE_PROP_BEEP2, 110)
                    }
                    SoundEffect.MUSHROOM_POP -> {
                        tone.startTone(ToneGenerator.TONE_DTMF_9, 80)
                        delay(70)
                        tone.startTone(ToneGenerator.TONE_DTMF_D, 100)
                    }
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

    fun release() {
        tts?.stop()
        tts?.shutdown()
        tts = null
        speechRecognizer?.destroy()
        speechRecognizer = null
    }
}
