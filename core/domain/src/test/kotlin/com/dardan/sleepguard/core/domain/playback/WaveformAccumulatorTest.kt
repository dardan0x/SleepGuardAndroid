package com.dardan.sleepguard.core.domain.playback

import kotlin.math.roundToInt
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import org.junit.Test

/** SleepCore's `WaveformAccumulatorTests`, ported. */
class WaveformAccumulatorTest {
    @Test
    fun `averages each bar and scales the loudest to one`() {
        val waveform = WaveformAccumulator(frames = 8, pointCount = 4)
        waveform.add(floatArrayOf(0.1f, -0.1f, 0.2f, -0.2f, 0.4f, -0.4f, 0.2f, 0.2f))
        assertEquals(listOf(0.25, 0.5, 1.0, 0.5), waveform.waveform.map { (it * 100).roundToInt() / 100.0 })
    }

    @Test
    fun `samples can arrive in pieces`() {
        val whole = WaveformAccumulator(frames = 6, pointCount = 3)
        whole.add(floatArrayOf(0.1f, 0.3f, 0.5f, 0.5f, 0.9f, 0.1f))
        val pieces = WaveformAccumulator(frames = 6, pointCount = 3)
        pieces.add(floatArrayOf(0.1f, 0.3f, 0.5f))
        pieces.add(floatArrayOf(0.5f, 0.9f))
        pieces.add(floatArrayOf(0.1f))
        assertEquals(whole.waveform, pieces.waveform)
    }

    /** Frames past the event's length (trailing silence in the file) are ignored. */
    @Test
    fun `frames past the limit are ignored`() {
        val waveform = WaveformAccumulator(frames = 4, pointCount = 2)
        waveform.add(floatArrayOf(0.5f, 0.5f, 0.25f, 0.25f, 1f, 1f, 1f, 1f))
        assertTrue(waveform.isFull)
        assertEquals(listOf(1f, 0.5f), waveform.waveform)
    }

    @Test
    fun `silence and no frames are flat`() {
        val silent = WaveformAccumulator(frames = 4, pointCount = 2)
        silent.add(floatArrayOf(0f, 0f, 0f, 0f))
        assertEquals(listOf(0f, 0f), silent.waveform)
        assertEquals(listOf(0f, 0f, 0f), WaveformAccumulator(frames = 0, pointCount = 3).waveform)
    }
}
