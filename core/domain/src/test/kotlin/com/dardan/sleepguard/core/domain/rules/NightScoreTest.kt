package com.dardan.sleepguard.core.domain.rules

import com.dardan.sleepguard.core.domain.model.RecordingGap
import com.dardan.sleepguard.core.domain.model.SleepStage
import com.dardan.sleepguard.core.domain.model.SleepStageSegment
import com.dardan.sleepguard.core.domain.model.SnoreBurst
import com.dardan.sleepguard.core.domain.model.SnoreIntensity
import com.dardan.sleepguard.core.domain.model.SoundCategory
import com.dardan.sleepguard.core.testing.Sample
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Duration.Companion.seconds

/**
 * Ported from SleepCore's `SessionMetricsTests` (NightMetricsTests.swift), the
 * score half: a night scored end to end with the default config. The comments
 * show the arithmetic.
 */
class NightScoreTest {
    private fun quietEvents(count: Int, every: Int, duration: Int) =
        (0 until count).map { Sample.event((it * every).seconds, duration.seconds, SnoreIntensity.QUIET) }

    // Baseline and duration

    @Test
    fun `clean eight hour night scores max`() = assertEquals(100, Sample.night().score())

    @Test
    fun `custom config max score is used`() = assertEquals(50, Sample.night().score(SleepScoreConfig(maxScore = 50)))

    @Test
    fun `short night is penalized`() = assertEquals(96, Sample.night(hours = 4.0).score()) // (6 h − 4 h) × 2 = 4

    @Test
    fun `night under three hours has no short sleep penalty`() = assertEquals(100, Sample.night(hours = 2.0).score())

    @Test
    fun `long night is penalized and capped`() {
        // (11 h − 9 h) × 1 = 2; (15 h − 9 h) × 1 = 6 → cap 5
        assertEquals(98, Sample.night(hours = 11.0).score())
        assertEquals(95, Sample.night(hours = 15.0).score())
    }

    // Snoring and intensity

    @Test
    fun `ten percent light snoring`() {
        // snoring 2880 / 28800 = 10 % × 0.85 = 8; events 1/8 h × 2.5 = 0; light ratio 1 × 10 = 10
        assertEquals(
            82,
            Sample.night(events = listOf(Sample.event(3600.seconds, 2880.seconds, SnoreIntensity.LIGHT))).score()
        )
    }

    @Test
    fun `intensity penalty is capped`() {
        // snoring 8; epic ratio 1 × 40 = 40 → cap 30
        assertEquals(
            62,
            Sample.night(events = listOf(Sample.event(3600.seconds, 2880.seconds, SnoreIntensity.EPIC))).score()
        )
    }

    @Test
    fun `score never drops below min`() {
        // snoring 100 % × 0.85 = 85 → cap 75; epic → cap 30; 100 − 105 → clamp 0
        assertEquals(
            0,
            Sample.night(events = listOf(Sample.event(0.seconds, 28800.seconds, SnoreIntensity.EPIC))).score()
        )
    }

    @Test
    fun `intensity ratios use burst sum, not event span`() {
        // Light spans 600 s with 60 s of bursts; epic 60 s, no bursts. Measured 120 s:
        // light 0.5 × 10 + epic 0.5 × 40 = 25. Snoring 660 / 28800 = 2.3 % × 0.85 = 1.
        val light = Sample.event(
            at = 3600.seconds,
            duration = 600.seconds,
            intensity = SnoreIntensity.LIGHT,
            bursts = listOf(SnoreBurst(0.seconds, 30.seconds), SnoreBurst(300.seconds, 330.seconds))
        )
        val epic = Sample.event((4 * 3600).seconds, 60.seconds, SnoreIntensity.EPIC)
        assertEquals(74, Sample.night(events = listOf(light, epic)).score())
    }

    // Events per hour

    @Test
    fun `many episodes are penalized`() {
        // 20 quiet 10 s events, 20 min apart → 20 episodes / 8 h × 2.5 = 6
        assertEquals(94, Sample.night(events = quietEvents(count = 20, every = 1200, duration = 10)).score())
    }

    @Test
    fun `micro episodes do not count as events`() =
        assertEquals(100, Sample.night(events = quietEvents(count = 20, every = 1200, duration = 2)).score())

    @Test
    fun `events within five minutes merge into one episode`() =
        assertEquals(100, Sample.night(events = quietEvents(count = 20, every = 120, duration = 10)).score())

    // Recording gaps

    @Test
    fun `gap where snoring resumed counts as snoring`() {
        // Uncovered gap: (60 + 2880) / 28800 = 10.2 % × 0.85 = 8
        val night = Sample.night(
            events = listOf(Sample.event(0.seconds, 60.seconds, SnoreIntensity.QUIET)),
            gaps = listOf(RecordingGap(7200.seconds, 2880.seconds))
        )
        assertEquals(2940.seconds, night.snoringDuration)
        assertEquals(92, night.score())
    }

    @Test
    fun `gap where snoring did not resume is ignored`() {
        val night = Sample.night(
            events = listOf(Sample.event(0.seconds, 60.seconds, SnoreIntensity.QUIET)),
            gaps = listOf(RecordingGap(7200.seconds, 2880.seconds, snoringResumed = false))
        )
        assertEquals(100, night.score())
    }

    @Test
    fun `gap inside an event is not double counted`() {
        // Event 0–3000 s covers the gap 600–1800 s → snoring stays 3000 s → 8
        val night = Sample.night(
            events = listOf(Sample.event(0.seconds, 3000.seconds, SnoreIntensity.QUIET)),
            gaps = listOf(RecordingGap(600.seconds, 1200.seconds))
        )
        assertEquals(3000.seconds, night.snoringDuration)
        assertEquals(92, night.score())
    }

    // Sleep talking and stages

    @Test
    fun `sleep talking is penalized`() {
        // 40 × 60 s: 8.33 % × 0.35 = 2.9 + 5/h × 0.8 = 4 → 6
        val events = (0 until 40).map {
            Sample.event((it * 600).seconds, 60.seconds, SnoreIntensity.QUIET, SoundCategory.SLEEP_TALKING)
        }
        assertEquals(94, Sample.night(events = events).score())
    }

    @Test
    fun `missing deep and REM is penalized and capped`() {
        // deep (15 − 0) × 0.6 = 9 + REM (18 − 0) × 0.4 = 7.2 → 16 → cap 15
        val stages = listOf(SleepStageSegment(SleepStage.LIGHT, 0.seconds, 28800.seconds))
        assertEquals(85, Sample.night(stages = stages).score())
    }

    @Test
    fun `healthy stages have no penalty`() {
        val stages = listOf(
            SleepStageSegment(SleepStage.DEEP, 0.seconds, 20.seconds),
            SleepStageSegment(SleepStage.REM, 20.seconds, 25.seconds),
            SleepStageSegment(SleepStage.AWAKE, 45.seconds, 5.seconds),
            SleepStageSegment(SleepStage.LIGHT, 50.seconds, 50.seconds)
        )
        assertEquals(100, Sample.night(stages = stages).score())
    }
}
