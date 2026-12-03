package com.dardan.sleepguard.core.domain.rules

import com.dardan.sleepguard.core.domain.model.RecordingGap
import com.dardan.sleepguard.core.domain.model.SleepStage
import com.dardan.sleepguard.core.domain.model.SleepStageSegment
import com.dardan.sleepguard.core.domain.model.SnoreIntensity
import com.dardan.sleepguard.core.domain.model.SoundCategory
import com.dardan.sleepguard.core.domain.model.StageStats
import com.dardan.sleepguard.core.testing.Sample
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.seconds

/**
 * Ported from SleepCore's `SessionMetricsTests` (NightMetricsTests.swift), the
 * durations and stats half; the score half is [NightScoreTest]. Same inputs,
 * same numbers, so both apps compute a night identically.
 */
class NightMetricsTest {
    private fun segment(stage: SleepStage, start: Int, duration: Int) =
        SleepStageSegment(stage, startOffset = start.seconds, duration = duration.seconds)

    @Test
    fun `gaps duration sums gaps`() {
        val night = Sample.night(
            gaps = listOf(RecordingGap(0.seconds, 600.seconds), RecordingGap(3600.seconds, 1200.seconds))
        )
        assertEquals(1800.seconds, night.gapsDuration)
    }

    @Test
    fun `snoring duration is the snoring event spans`() {
        assertEquals(2880.seconds, Sample.night(events = listOf(Sample.event(0.seconds, 2880.seconds))).snoringDuration)
    }

    @Test
    fun `sleep talking stats count only sleep talking`() {
        val night = Sample.night(
            events = listOf(
                Sample.event(0.seconds, 60.seconds, category = SoundCategory.SLEEP_TALKING),
                Sample.event(600.seconds, 84.seconds, category = SoundCategory.SLEEP_TALKING),
                Sample.event(1200.seconds, 500.seconds)
            )
        )
        assertEquals(2, night.sleepTalkingEvents.size)
        assertEquals(144.seconds, night.sleepTalkingDuration)
        assertEquals(500.seconds, night.snoringDuration)
    }

    @Test
    fun `stage stats are null without stage time`() {
        assertNull(Sample.night().stageStats)
        assertNull(Sample.night(stages = listOf(segment(SleepStage.DEEP, 0, 0))).stageStats)
    }

    @Test
    fun `stage stats are percentages of the stage total`() {
        val night = Sample.night(
            stages = listOf(
                segment(SleepStage.DEEP, 0, 30),
                segment(SleepStage.LIGHT, 30, 40),
                segment(SleepStage.REM, 70, 10),
                segment(SleepStage.DEEP, 80, 10),
                segment(SleepStage.AWAKE, 90, 10)
            )
        )
        assertEquals(StageStats(awakePct = 10.0, remPct = 10.0, lightPct = 40.0, deepPct = 40.0), night.stageStats)
    }

    @Test
    fun `summary carries score, snoring and events`() {
        val night = Sample.night(events = listOf(Sample.event(3600.seconds, 2880.seconds, SnoreIntensity.LIGHT)))
        val summary = night.summary()
        assertEquals(night.id, summary.id)
        assertEquals(82, summary.score)
        assertEquals(2880.seconds, summary.snoringDuration)
        assertEquals(1, summary.eventCount)
        assertEquals(8.hours, summary.duration)
    }
}
