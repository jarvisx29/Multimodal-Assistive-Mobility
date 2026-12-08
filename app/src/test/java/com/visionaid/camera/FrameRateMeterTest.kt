package com.visionaid.camera

import org.junit.Assert.assertEquals
import org.junit.Test

class FrameRateMeterTest {
    private val ms = 1_000_000L

    @Test fun `steady 30 fps is measured as 30`() {
        val meter = FrameRateMeter()
        var fps = 0.0
        for (i in 0 until 90) fps = meter.onFrame(i * 33_333_333L)
        assertEquals(30.0, fps, 0.1)
    }

    @Test fun `single frame reports zero`() {
        assertEquals(0.0, FrameRateMeter().onFrame(0L), 0.0)
    }

    @Test fun `old frames fall out of the window after a stall`() {
        val meter = FrameRateMeter()
        for (i in 0 until 30) meter.onFrame(i * 33 * ms)       // ~30 fps for 1 s
        val afterStall = meter.onFrame(5_000 * ms)              // next frame 4 s later
        assertEquals(0.0, afterStall, 0.0)                      // only one frame in window
        val resumed = meter.onFrame(5_100 * ms)
        assertEquals(10.0, resumed, 0.01)                       // 2 frames 100 ms apart
    }
}
