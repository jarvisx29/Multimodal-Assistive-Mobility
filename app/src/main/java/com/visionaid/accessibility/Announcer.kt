package com.visionaid.accessibility

import android.content.Context
import android.view.accessibility.AccessibilityManager
import com.visionaid.speech.Speaker
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** A status message for the UI's live region. [id] changes every time, even for repeated text. */
data class LiveMessage(val text: String, val id: Long)

/**
 * Single place that tells the user about status changes ("Camera on", errors, help).
 *
 * Avoids two voices talking at once:
 * - If TalkBack (or another screen reader) is running, the message goes into a polite live
 *   region and TalkBack reads it in the user's own TalkBack voice and speed.
 * - Otherwise our own TTS speaks it.
 *
 * Safety alerts (Phase 4) do NOT go through here. They always use TTS + haptics directly,
 * because a warning must never depend on how a screen reader queues messages.
 */
class Announcer(context: Context, private val speaker: Speaker) {

    private val accessibilityManager =
        context.applicationContext.getSystemService(Context.ACCESSIBILITY_SERVICE) as AccessibilityManager

    private val _liveMessage = MutableStateFlow(LiveMessage("", 0))
    val liveMessage: StateFlow<LiveMessage> = _liveMessage.asStateFlow()

    private var lastMessage: String? = null

    val isScreenReaderOn: Boolean
        get() = accessibilityManager.isEnabled && accessibilityManager.isTouchExplorationEnabled

    fun announce(text: String, interrupt: Boolean = false) {
        lastMessage = text
        _liveMessage.value = LiveMessage(text, _liveMessage.value.id + 1)
        if (!isScreenReaderOn) {
            speaker.speak(text, if (interrupt) Speaker.Priority.URGENT else Speaker.Priority.NORMAL)
        }
    }

    /** Re-announces the last message. Returns false if nothing has been said yet. */
    fun repeatLast(): Boolean {
        val text = lastMessage ?: return false
        announce(text, interrupt = true)
        return true
    }
}
