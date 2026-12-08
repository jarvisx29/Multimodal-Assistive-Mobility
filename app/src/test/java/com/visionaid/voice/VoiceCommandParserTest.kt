package com.visionaid.voice

import org.junit.Assert.assertEquals
import org.junit.Test

class VoiceCommandParserTest {

    @Test fun `start phrases start assistance`() {
        listOf("start", "Start assistance", "please begin", "turn on the camera", "resume").forEach {
            assertEquals(it, VoiceCommand.StartAssistance, VoiceCommandParser.parse(it))
        }
    }

    @Test fun `stop phrases stop assistance`() {
        listOf("stop", "Stop assistance.", "pause", "turn off", "camera off").forEach {
            assertEquals(it, VoiceCommand.StopAssistance, VoiceCommandParser.parse(it))
        }
    }

    @Test fun `stop wins over start when both words appear`() {
        assertEquals(VoiceCommand.StopAssistance, VoiceCommandParser.parse("stop, don't start"))
    }

    @Test fun `settings help and repeat`() {
        assertEquals(VoiceCommand.OpenSettings, VoiceCommandParser.parse("open settings"))
        assertEquals(VoiceCommand.Help, VoiceCommandParser.parse("What can you do?"))
        assertEquals(VoiceCommand.Repeat, VoiceCommandParser.parse("say that again"))
    }

    @Test fun `words inside other words do not match`() {
        // "restart" must not be read as "start"; "stopwatch" must not be read as "stop".
        assertEquals(VoiceCommand.Unknown("restart"), VoiceCommandParser.parse("restart"))
        assertEquals(VoiceCommand.Unknown("stopwatch"), VoiceCommandParser.parse("stopwatch"))
    }

    @Test fun `later recognizer alternatives are used when the first does not match`() {
        assertEquals(
            VoiceCommand.StartAssistance,
            VoiceCommandParser.parse(listOf("star", "start")),
        )
    }

    @Test fun `unknown keeps the first heard text`() {
        assertEquals(
            VoiceCommand.Unknown("where is the metro"),
            VoiceCommandParser.parse(listOf("where is the metro", "wear is the metro")),
        )
    }

    @Test fun `empty input is unknown`() {
        assertEquals(VoiceCommand.Unknown(""), VoiceCommandParser.parse(emptyList()))
    }
}
