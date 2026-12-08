package com.visionaid.camera

/**
 * Measures frames per second over a sliding time window. Pure Kotlin so it can be unit-tested
 * with synthetic timestamps; the camera analyzer passes in System.nanoTime().
 */
class FrameRateMeter(private val windowNanos: Long = 1_000_000_000L) {
    private val timestamps = ArrayDeque<Long>()

    /** Records a frame at [nowNanos] and returns the current rate in frames per second. */
    fun onFrame(nowNanos: Long): Double {
        timestamps.addLast(nowNanos)
        while (timestamps.isNotEmpty() && nowNanos - timestamps.first() > windowNanos) {
            timestamps.removeFirst()
        }
        if (timestamps.size < 2) return 0.0
        val spanNanos = timestamps.last() - timestamps.first()
        if (spanNanos <= 0L) return 0.0
        return (timestamps.size - 1) * 1_000_000_000.0 / spanNanos
    }
}
