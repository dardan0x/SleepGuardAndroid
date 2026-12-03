package com.dardan.sleepguard.core.domain.detection

import java.time.Instant
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Ported from SleepCore's `SampleDecimatorTests`: per-buffer readings become 20 Hz samples. */
class SampleDecimatorTest {
    private val t0 = Instant.ofEpochSecond(1_000_000)

    private fun at(seconds: Double): Instant = t0.plusNanos(Math.round(seconds * 1e9))

    private fun millisSince(time: Instant) = java.time.Duration.between(t0, time).toNanos() / 1e6

    /** A level that steps every 0.5 s, read at [hz], decimated: (level, ms since t0). */
    private fun samples(hz: Double, seconds: Double): List<Pair<Int, Double>> {
        val decimator = SampleDecimator<Int>()
        val out = mutableListOf<Pair<Int, Double>>()
        var elapsed = 0.0
        while (elapsed <= seconds) {
            for (sample in decimator.add((elapsed / 0.5).toInt(), at(elapsed))) {
                out += sample.reading to millisSince(sample.time)
            }
            elapsed += 1 / hz
        }
        return out
    }

    @Test
    fun `twenty samples a second on a fixed grid`() {
        val out = samples(hz = 47.0, seconds = 2.0)
        assertTrue(out.size == 39 || out.size == 40, "${out.size}")
        out.forEachIndexed { index, (_, ms) -> assertEquals((index + 1) * 50.0, ms, 1e-6) }
    }

    @Test
    fun `43 and 47 Hz give the same samples`() {
        val slow = samples(hz = 43.0, seconds = 3.0)
        val fast = samples(hz = 47.0, seconds = 3.0)
        val count = minOf(slow.size, fast.size)
        assertTrue(count >= 58)
        // Away from the steps, the latest reading at a window's end is the same level.
        for (index in 0 until count) {
            if (fast[index].second % 500.0 <= 60.0) continue
            assertEquals(slow[index], fast[index])
        }
    }

    @Test
    fun `a late buffer fills the windows it missed with the previous reading`() {
        val decimator = SampleDecimator<Int>()
        decimator.add(1, t0)
        val out = decimator.add(2, at(0.16))
        assertEquals(listOf(1, 1, 1), out.map { it.reading })
        assertEquals(listOf(50.0, 100.0, 150.0), out.map { millisSince(it.time) })
    }

    @Test
    fun `a pause doesn't replay stale readings`() {
        val decimator = SampleDecimator<Int>()
        decimator.add(1, t0)
        assertTrue(decimator.add(2, at(30.0)).isEmpty())
        assertEquals(listOf(2), decimator.add(3, at(30.06)).map { it.reading })
    }
}
