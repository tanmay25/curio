package com.curio.app.voice

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import timber.log.Timber
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TtsWrapper @Inject constructor(
    @ApplicationContext private val context: Context
) : TextToSpeech.OnInitListener {

    private var tts: TextToSpeech? = null
    private var initialized = false

    private val _isSpeaking = MutableStateFlow(false)
    val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()

    init {
        tts = TextToSpeech(context, this)
    }

    override fun onInit(status: Int) {
        initialized = (status == TextToSpeech.SUCCESS)
        if (!initialized) Timber.e("TTS initialization failed with status: $status")
    }

    fun configure(speedRate: Float, pitch: Float, language: String) {
        val engine = tts ?: return
        engine.setSpeechRate(speedRate)
        engine.setPitch(pitch)
        val locale = runCatching { Locale.forLanguageTag(language) }.getOrDefault(Locale.US)
        if (engine.setLanguage(locale) < TextToSpeech.LANG_AVAILABLE) {
            Timber.w("TTS language '$language' not supported, falling back to en-US")
            engine.setLanguage(Locale.US)
        }
    }

    fun speak(text: String) {
        if (!initialized) {
            Timber.w("TTS not ready yet")
            return
        }
        tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) { _isSpeaking.value = true }
            override fun onDone(utteranceId: String?) { _isSpeaking.value = false }
            @Suppress("OVERRIDE_DEPRECATION")
            override fun onError(utteranceId: String?) { _isSpeaking.value = false }
        })
        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, UTTERANCE_ID)
    }

    fun stop() {
        tts?.stop()
        _isSpeaking.value = false
    }

    companion object {
        private const val UTTERANCE_ID = "curio_reply"
    }
}
