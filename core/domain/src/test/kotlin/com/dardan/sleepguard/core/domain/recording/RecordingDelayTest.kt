package com.dardan.sleepguard.core.domain.recording

import java.time.Instant
import kotlin.test.Test
import kotlin.test.assertEquals

/** Ported from SleepCore's `RecordingDelayTests`. */
class RecordingDelayTest {
    @Test
    fun `the options, and a stored value that isn't one is off`() {
        assertEquals(listOf(0, 15, 30, 45, 60), RecordingDelay.options)
        assertEquals(30, RecordingDelay.valid(30))
        assertEquals(0, RecordingDelay.valid(20))
    }

    @Test
    fun `the countdown rounds up and never goes below zero`() {
        val now = Instant.ofEpochSecond(1_000_000)
        assertEquals(1_800, RecordingDelay.secondsLeft(now.plusMillis(1_799_200), now))
        assertEquals(0, RecordingDelay.secondsLeft(now.minusSeconds(5), now))
        assertEquals("30:00", RecordingDelay.countdownText(1_800))
        assertEquals("60:00", RecordingDelay.countdownText(3_600))
        assertEquals("01:01", RecordingDelay.countdownText(61))
        assertEquals("00:00", RecordingDelay.countdownText(-1))
    }
}
