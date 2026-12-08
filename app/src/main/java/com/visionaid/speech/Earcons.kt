package com.visionaid.speech

import android.media.AudioManager
import android.media.ToneGenerator
import android.util.Log

/** Short non-speech sounds. Phase 1 uses one: the "now listening" beep. */
class Earcons {
    private val toneGenerator: ToneGenerator? = try {
        ToneGenerator(AudioManager.STREAM_ACCESSIBILITY, 80)
    } catch (e: RuntimeException) {
        Log.w("Earcons", "ToneGenerator unavailable", e)
        null
    }

    fun listeningStarted() {
        toneGenerator?.startTone(ToneGenerator.TONE_PROP_BEEP, 150)
    }

    fun release() {
        toneGenerator?.release()
    }
}
