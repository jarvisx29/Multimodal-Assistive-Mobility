package com.visionaid.settings

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.settingsStore: DataStore<Preferences> by preferencesDataStore(name = "user_settings")

/** Persists [UserSettings] on the device with Jetpack DataStore. Nothing leaves the phone. */
class SettingsRepository(context: Context) {

    private val store = context.applicationContext.settingsStore

    private object Keys {
        val ONBOARDING_COMPLETE = booleanPreferencesKey("onboarding_complete")
        val SPEECH_RATE = stringPreferencesKey("speech_rate")
        val AUDIO_ALERTS = booleanPreferencesKey("audio_alerts")
        val HAPTIC_ALERTS = booleanPreferencesKey("haptic_alerts")
        val VERBOSITY = stringPreferencesKey("verbosity")
        val SHOW_DEBUG_OVERLAY = booleanPreferencesKey("show_debug_overlay")
    }

    val settings: Flow<UserSettings> = store.data.map { prefs ->
        val defaults = UserSettings()
        UserSettings(
            onboardingComplete = prefs[Keys.ONBOARDING_COMPLETE] ?: defaults.onboardingComplete,
            speechRate = enumOrDefault(prefs[Keys.SPEECH_RATE], defaults.speechRate),
            audioAlerts = prefs[Keys.AUDIO_ALERTS] ?: defaults.audioAlerts,
            hapticAlerts = prefs[Keys.HAPTIC_ALERTS] ?: defaults.hapticAlerts,
            verbosity = enumOrDefault(prefs[Keys.VERBOSITY], defaults.verbosity),
            showDebugOverlay = prefs[Keys.SHOW_DEBUG_OVERLAY] ?: defaults.showDebugOverlay,
        )
    }

    suspend fun setOnboardingComplete(value: Boolean) = store.edit { it[Keys.ONBOARDING_COMPLETE] = value }
    suspend fun setSpeechRate(value: SpeechRate) = store.edit { it[Keys.SPEECH_RATE] = value.name }
    suspend fun setAudioAlerts(value: Boolean) = store.edit { it[Keys.AUDIO_ALERTS] = value }
    suspend fun setHapticAlerts(value: Boolean) = store.edit { it[Keys.HAPTIC_ALERTS] = value }
    suspend fun setVerbosity(value: Verbosity) = store.edit { it[Keys.VERBOSITY] = value.name }
    suspend fun setShowDebugOverlay(value: Boolean) = store.edit { it[Keys.SHOW_DEBUG_OVERLAY] = value }

    private inline fun <reified T : Enum<T>> enumOrDefault(stored: String?, default: T): T =
        stored?.let { name -> enumValues<T>().firstOrNull { it.name == name } } ?: default
}
