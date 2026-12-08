package com.visionaid.settings

/** How fast the text-to-speech engine talks. Values are Android TTS rate multipliers. */
enum class SpeechRate(val ttsMultiplier: Float) {
    SLOW(0.8f),
    NORMAL(1.0f),
    FAST(1.35f),
}

/** How much the app says. Used by the alert engine (Phase 4) and voice answers (Phase 5). */
enum class Verbosity { BRIEF, DETAILED }

/**
 * Everything the user can configure. Alert switches are stored now and read by the
 * obstacle-alert engine once it exists (Phase 4).
 */
data class UserSettings(
    val onboardingComplete: Boolean = false,
    val speechRate: SpeechRate = SpeechRate.NORMAL,
    val audioAlerts: Boolean = true,
    val hapticAlerts: Boolean = true,
    val verbosity: Verbosity = Verbosity.BRIEF,
    val showDebugOverlay: Boolean = false,
)
