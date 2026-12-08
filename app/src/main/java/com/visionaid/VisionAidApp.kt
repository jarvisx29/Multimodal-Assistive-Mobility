package com.visionaid

import android.app.Application
import com.visionaid.settings.SettingsRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

class VisionAidApp : Application() {

    lateinit var container: AppContainer
        private set

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Main)

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        applySpeechRateFromSettings(container.settingsRepository)
    }

    /** Keeps the TTS speed in sync with the saved setting for the whole app lifetime. */
    private fun applySpeechRateFromSettings(repository: SettingsRepository) {
        appScope.launch {
            repository.settings
                .map { it.speechRate }
                .distinctUntilChanged()
                .collect { container.speaker.setSpeechRate(it.ttsMultiplier) }
        }
    }
}
