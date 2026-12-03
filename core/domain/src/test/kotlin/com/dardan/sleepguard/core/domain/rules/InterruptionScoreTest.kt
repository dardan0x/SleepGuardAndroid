package com.dardan.sleepguard.core.domain.rules

import com.dardan.sleepguard.core.domain.model.RecordingGap
import com.dardan.sleepguard.core.testing.Sample
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.time.Duration
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds

/**
 * Ported from SleepCore's `CaptureInterruptionTests`, the score cases: an
 * interruption (a call) is left out of the percentages; melody gaps are not.
 */
class InterruptionScoreTest {
    @Test
    fun `interruption time is left out of the snoring percentage`() {
        // 8 h night, 48 min snoring. 4 h interrupted: 48 min of 4 h measured = 20%.
        val snoringEvent = Sample.event(600.seconds, 48.minutes)
        val interrupted = Sample.night(
            events = listOf(snoringEvent),
            gaps = listOf(
                RecordingGap(4.hours, 4.hours, snoringResumed = false, kind = RecordingGap.Kind.INTERRUPTION)
            )
        )
        val uninterrupted = Sample.night(events = listOf(snoringEvent))
        assertEquals(4.hours, interrupted.scoreInputs.unmeasuredDuration)
        assertTrue(interrupted.score() < uninterrupted.score())
    }

    @Test
    fun `melody gaps score as before`() {
        val melody = Sample.night(
            events = listOf(Sample.event(600.seconds)),
            gaps = listOf(
                RecordingGap(3600.seconds, 60.seconds, snoringResumed = true, kind = RecordingGap.Kind.MELODY)
            )
        )
        assertEquals(Duration.ZERO, melody.scoreInputs.unmeasuredDuration)
        assertEquals(60.seconds, melody.melodyGapsDuration)
        assertEquals(Duration.ZERO, melody.interruptionDuration)
    }
}
