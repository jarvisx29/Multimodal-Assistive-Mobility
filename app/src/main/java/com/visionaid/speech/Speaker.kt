package com.visionaid.speech

import android.content.Context
import android.media.AudioAttributes
import android.speech.tts.TextToSpeech
import android.util.Log
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale
import java.util.concurrent.atomic.AtomicLong

/**
 * Thin wrapper around Android's on-device TextToSpeech engine.
 *
 * - Works offline once the phone has a downloaded voice.
 * - Messages spoken before the engine is ready are queued, not lost.
 * - [Priority.URGENT] interrupts whatever is being said. Phase 4 safety alerts rely on this.
 */
class Speaker(context: Context) : TextToSpeech.OnInitListener {

    enum class Priority { NORMAL, URGENT }

    sealed interface Status {
        data object Initializing : Status
        data object Ready : Status
        data class Unavailable(val reason: String) : Status
    }

    private val _status = MutableStateFlow<Status>(Status.Initializing)
    val status: StateFlow<Status> = _status.asStateFlow()

    private val pending = ArrayDeque<Pair<String, Priority>>()
    private val utteranceCounter = AtomicLong()
    private var rate = 1.0f

    private val tts = TextToSpeech(context.applicationContext, this)

    override fun onInit(status: Int) {
        if (status != TextToSpeech.SUCCESS) {
            _status.value = Status.Unavailable("TextToSpeech init failed with code $status")
            Log.e(TAG, "TTS init failed: $status")
            return
        }
        val languageResult = tts.setLanguage(Locale.getDefault()).let { result ->
            if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                Log.w(TAG, "Default locale ${Locale.getDefault()} unsupported, falling back to English")
                tts.setLanguage(Locale.ENGLISH)
            } else {
                result
            }
        }
        if (languageResult == TextToSpeech.LANG_MISSING_DATA || languageResult == TextToSpeech.LANG_NOT_SUPPORTED) {
            _status.value = Status.Unavailable("No usable TTS voice installed")
            return
        }
        // Accessibility usage: plays alongside TalkBack and is treated as assistive audio.
        tts.setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ASSISTANCE_ACCESSIBILITY)
                .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                .build()
        )
        tts.setSpeechRate(rate)
        _status.value = Status.Ready
        synchronized(pending) {
            while (pending.isNotEmpty()) {
                val (text, priority) = pending.removeFirst()
                speakNow(text, priority)
            }
        }
    }

    fun speak(text: String, priority: Priority = Priority.NORMAL) {
        if (text.isBlank()) return
        when (_status.value) {
            Status.Ready -> speakNow(text, priority)
            Status.Initializing -> synchronized(pending) {
                if (priority == Priority.URGENT) pending.clear()
                pending.addLast(text to priority)
            }
            is Status.Unavailable -> Log.w(TAG, "TTS unavailable, dropped: $text")
        }
    }

    fun setSpeechRate(multiplier: Float) {
        rate = multiplier
        if (_status.value == Status.Ready) tts.setSpeechRate(multiplier)
    }

    /** Stops speech immediately, e.g. before the microphone opens so we don't hear ourselves. */
    fun stop() {
        synchronized(pending) { pending.clear() }
        if (_status.value == Status.Ready) tts.stop()
    }

    fun shutdown() {
        tts.stop()
        tts.shutdown()
    }

    private fun speakNow(text: String, priority: Priority) {
        val mode = if (priority == Priority.URGENT) TextToSpeech.QUEUE_FLUSH else TextToSpeech.QUEUE_ADD
        tts.speak(text, mode, null, "u${utteranceCounter.incrementAndGet()}")
    }

    private companion object {
        const val TAG = "Speaker"
    }
}
