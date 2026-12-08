package com.visionaid

import android.content.Context
import com.visionaid.accessibility.Announcer
import com.visionaid.settings.SettingsRepository
import com.visionaid.speech.Earcons
import com.visionaid.speech.Speaker
import com.visionaid.speech.VoiceInput

/**
 * Manual dependency wiring. The app is small enough that a DI framework would add more
 * complexity than it removes.
 */
class AppContainer(context: Context) {
    val settingsRepository = SettingsRepository(context)
    val speaker = Speaker(context)
    val announcer = Announcer(context, speaker)
    val earcons = Earcons()

    /** Created on first use: SpeechRecognizer must be created on the main thread. */
    val voiceInput: VoiceInput by lazy { VoiceInput(context) }
}
