package com.visionaid.voice

/**
 * The small fixed command set for Phase 1. Phase 5 replaces the Unknown branch with
 * full intent classification (vision / OCR / navigation / scene description).
 */
sealed interface VoiceCommand {
    data object StartAssistance : VoiceCommand
    data object StopAssistance : VoiceCommand
    data object OpenSettings : VoiceCommand
    data object Help : VoiceCommand
    data object Repeat : VoiceCommand
    data class Unknown(val heard: String) : VoiceCommand
}

/**
 * Keyword-based parser. It is deliberately rule-based and predictable: the same words always
 * do the same thing, it works offline, and it can be unit-tested.
 */
object VoiceCommandParser {

    // Order matters: "stop" is checked before "start" so "stop assistance" never starts it.
    private val rules: List<Pair<VoiceCommand, List<String>>> = listOf(
        VoiceCommand.StopAssistance to listOf("stop", "pause", "turn off", "camera off", "switch off", "end assistance"),
        VoiceCommand.StartAssistance to listOf("start", "begin", "resume", "turn on", "camera on", "switch on"),
        VoiceCommand.OpenSettings to listOf("settings", "setting", "options", "preferences"),
        VoiceCommand.Repeat to listOf("repeat", "say again", "say that again", "what did you say", "pardon"),
        VoiceCommand.Help to listOf("help", "what can you do", "commands", "how does this work"),
    )

    /** Tries each recognizer alternative in order and returns the first one that matches a rule. */
    fun parse(alternatives: List<String>): VoiceCommand {
        for (alternative in alternatives) {
            val normalized = normalize(alternative)
            if (normalized.isEmpty()) continue
            val padded = " $normalized "
            for ((command, phrases) in rules) {
                if (phrases.any { padded.contains(" $it ") }) return command
            }
        }
        return VoiceCommand.Unknown(alternatives.firstOrNull()?.trim().orEmpty())
    }

    fun parse(text: String): VoiceCommand = parse(listOf(text))

    internal fun normalize(text: String): String =
        text.lowercase()
            .replace(Regex("[^a-z0-9' ]"), " ")
            .replace(Regex("\\s+"), " ")
            .trim()
}
