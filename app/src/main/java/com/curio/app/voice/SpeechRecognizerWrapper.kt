package com.curio.app.voice

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SpeechRecognizerWrapper @Inject constructor(
    @ApplicationContext private val context: Context
) : RecognitionListener {

    sealed class State {
        object Idle : State()
        object Listening : State()
        data class Result(val text: String) : State()
        /**
         * @param userMessage non-null means show this to the user; null means silent reset.
         */
        data class Error(val code: Int, val userMessage: String? = null) : State()
    }

    private val _state = MutableStateFlow<State>(State.Idle)
    val state: StateFlow<State> = _state.asStateFlow()

    private var recognizer: SpeechRecognizer? = null

    /** Must be called from the main thread. */
    fun startListening(language: String = "en-US") {
        if (!SpeechRecognizer.isRecognitionAvailable(context)) {
            Timber.w("SpeechRecognizer not available (emulator or missing Google Play Services)")
            _state.value = State.Error(
                SpeechRecognizer.ERROR_CLIENT,
                "Voice input needs Google Play Services. Use the keyboard icon to type instead."
            )
            return
        }
        destroyRecognizer()
        recognizer = SpeechRecognizer.createSpeechRecognizer(context).also { sr ->
            sr.setRecognitionListener(this)
            sr.startListening(Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, language)
                putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
            })
        }
        _state.value = State.Listening
    }

    /** Must be called from the main thread. */
    fun stopListening() {
        recognizer?.stopListening()
        destroyRecognizer()
        _state.value = State.Idle
    }

    private fun destroyRecognizer() {
        recognizer?.destroy()
        recognizer = null
    }

    // RecognitionListener — all callbacks fire on the main thread

    override fun onResults(results: Bundle?) {
        val text = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull()
        destroyRecognizer()
        _state.value = if (text != null) State.Result(text) else State.Idle
    }

    override fun onError(error: Int) {
        Timber.w("SpeechRecognizer error: $error (${errorName(error)})")
        destroyRecognizer()
        // Only surface errors the user can act on; quiet-fail for transient/expected ones.
        val msg = when (error) {
            SpeechRecognizer.ERROR_NO_MATCH,
            SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> null   // user just didn't speak — silent reset
            SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "Microphone permission required"
            SpeechRecognizer.ERROR_AUDIO -> "Microphone error — please try again"
            SpeechRecognizer.ERROR_NETWORK,
            SpeechRecognizer.ERROR_NETWORK_TIMEOUT -> "Network error — check your connection"
            SpeechRecognizer.ERROR_RECOGNIZER_BUSY -> "Recognizer busy — please try again"
            else -> null
        }
        _state.value = State.Error(error, msg)
    }

    override fun onReadyForSpeech(params: Bundle?) {}
    override fun onBeginningOfSpeech() {}
    override fun onRmsChanged(rmsdB: Float) {}
    override fun onBufferReceived(buffer: ByteArray?) {}
    override fun onEndOfSpeech() {}
    override fun onPartialResults(partialResults: Bundle?) {}
    override fun onEvent(eventType: Int, params: Bundle?) {}

    private fun errorName(code: Int) = when (code) {
        SpeechRecognizer.ERROR_AUDIO -> "ERROR_AUDIO"
        SpeechRecognizer.ERROR_CLIENT -> "ERROR_CLIENT"
        SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "ERROR_INSUFFICIENT_PERMISSIONS"
        SpeechRecognizer.ERROR_NETWORK -> "ERROR_NETWORK"
        SpeechRecognizer.ERROR_NETWORK_TIMEOUT -> "ERROR_NETWORK_TIMEOUT"
        SpeechRecognizer.ERROR_NO_MATCH -> "ERROR_NO_MATCH"
        SpeechRecognizer.ERROR_RECOGNIZER_BUSY -> "ERROR_RECOGNIZER_BUSY"
        SpeechRecognizer.ERROR_SERVER -> "ERROR_SERVER"
        SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "ERROR_SPEECH_TIMEOUT"
        else -> "UNKNOWN($code)"
    }
}
