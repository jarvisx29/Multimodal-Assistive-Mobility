package com.visionaid.speech

import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.util.Log
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Speech-to-text using Android's SpeechRecognizer.
 *
 * Prefers the on-device recognizer (Android 13+ where installed) so commands work offline.
 * If on-device recognition fails because the language pack is missing, it retries once with
 * the default recognizer, which may use the network.
 *
 * Must be used from the main thread (SpeechRecognizer requirement).
 */
class VoiceInput(context: Context) {

    enum class ErrorKind { NO_MATCH, NO_PERMISSION, UNAVAILABLE, NETWORK, BUSY, OTHER }

    sealed interface State {
        data object Idle : State
        data object Listening : State
        /** All alternatives the recognizer returned, best first. */
        data class Heard(val alternatives: List<String>) : State
        data class Failed(val kind: ErrorKind) : State
    }

    private val appContext = context.applicationContext
    private val _state = MutableStateFlow<State>(State.Idle)
    val state: StateFlow<State> = _state.asStateFlow()

    private var recognizer: SpeechRecognizer? = null
    private var usingOnDevice = false
    private var onDeviceFailedOnce = false

    /** True if any speech recognizer exists on this phone. */
    val isAvailable: Boolean
        get() = SpeechRecognizer.isRecognitionAvailable(appContext) || onDeviceAvailable()

    fun start() {
        if (!isAvailable) {
            _state.value = State.Failed(ErrorKind.UNAVAILABLE)
            return
        }
        val r = recognizer ?: createRecognizer().also { recognizer = it }
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 3)
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, false)
            putExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE, true)
        }
        _state.value = State.Listening
        r.startListening(intent)
    }

    fun cancel() {
        recognizer?.cancel()
        _state.value = State.Idle
    }

    /** Call after the UI has consumed a Heard/Failed state. */
    fun acknowledge() {
        if (_state.value !is State.Listening) _state.value = State.Idle
    }

    fun destroy() {
        recognizer?.destroy()
        recognizer = null
    }

    private fun onDeviceAvailable(): Boolean =
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            SpeechRecognizer.isOnDeviceRecognitionAvailable(appContext)

    private fun createRecognizer(): SpeechRecognizer {
        usingOnDevice = !onDeviceFailedOnce && onDeviceAvailable()
        val r = if (usingOnDevice && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            SpeechRecognizer.createOnDeviceSpeechRecognizer(appContext)
        } else {
            SpeechRecognizer.createSpeechRecognizer(appContext)
        }
        Log.i(TAG, "Created ${if (usingOnDevice) "on-device" else "default"} speech recognizer")
        r.setRecognitionListener(listener)
        return r
    }

    private val listener = object : RecognitionListener {
        override fun onResults(results: Bundle?) {
            val texts = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION).orEmpty()
                .filter { it.isNotBlank() }
            _state.value = if (texts.isEmpty()) State.Failed(ErrorKind.NO_MATCH) else State.Heard(texts)
        }

        override fun onError(error: Int) {
            Log.w(TAG, "Recognition error $error (onDevice=$usingOnDevice)")
            if (usingOnDevice && isLanguagePackError(error)) {
                // Language pack missing for the on-device engine: rebuild with the default one and retry.
                onDeviceFailedOnce = true
                recognizer?.destroy()
                recognizer = null
                start()
                return
            }
            _state.value = State.Failed(mapError(error))
        }

        override fun onReadyForSpeech(params: Bundle?) = Unit
        override fun onBeginningOfSpeech() = Unit
        override fun onRmsChanged(rmsdB: Float) = Unit
        override fun onBufferReceived(buffer: ByteArray?) = Unit
        override fun onEndOfSpeech() = Unit
        override fun onPartialResults(partialResults: Bundle?) = Unit
        override fun onEvent(eventType: Int, params: Bundle?) = Unit
    }

    private fun isLanguagePackError(error: Int): Boolean =
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
            (error == SpeechRecognizer.ERROR_LANGUAGE_NOT_SUPPORTED ||
                error == SpeechRecognizer.ERROR_LANGUAGE_UNAVAILABLE)

    private fun mapError(error: Int): ErrorKind = when (error) {
        SpeechRecognizer.ERROR_NO_MATCH, SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> ErrorKind.NO_MATCH
        SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> ErrorKind.NO_PERMISSION
        SpeechRecognizer.ERROR_NETWORK, SpeechRecognizer.ERROR_NETWORK_TIMEOUT,
        SpeechRecognizer.ERROR_SERVER -> ErrorKind.NETWORK
        SpeechRecognizer.ERROR_RECOGNIZER_BUSY -> ErrorKind.BUSY
        else -> ErrorKind.OTHER
    }

    private companion object {
        const val TAG = "VoiceInput"
    }
}
