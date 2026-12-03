package com.dardan.sleepguard.adapter.persistence.room

import com.dardan.sleepguard.core.domain.model.Night
import com.dardan.sleepguard.core.domain.model.RecordingGap
import com.dardan.sleepguard.core.domain.model.SleepStage
import com.dardan.sleepguard.core.domain.model.SleepStageSegment
import com.dardan.sleepguard.core.domain.model.SnoreBurst
import com.dardan.sleepguard.core.domain.model.SnoreIntensity
import com.dardan.sleepguard.core.domain.model.SoundCategory
import com.dardan.sleepguard.core.domain.rules.summary
import com.dardan.sleepguard.core.testing.Sample
import kotlin.test.assertEquals
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds
import org.junit.Test

/** Domain → record → domain gives the same value, every field included. */
class NightMappersTest {
    private val night = Sample.night(
        events = listOf(
            Sample.event(
                at = 3600.seconds,
                intensity = SnoreIntensity.EPIC,
                bursts = listOf(SnoreBurst(0.seconds, 4.seconds), SnoreBurst(6.seconds, 9.seconds)),
                clipFileName = "loud.m4a"
            ).copy(
                averageConfidence = 0.875,
                averageSpectralScore = 0.625,
                dominantFrequency = 140.5,
                spectralCentroid = 410.25,
                lowFreqRatio = 0.75
            ),
            Sample.event(at = 600.seconds, category = SoundCategory.SLEEP_TALKING, intensity = SnoreIntensity.QUIET)
        ),
        gaps = listOf(
            RecordingGap(startOffset = 1200.seconds, duration = 90.seconds, snoringResumed = false),
            RecordingGap(startOffset = 7200.seconds, duration = 5.minutes, kind = RecordingGap.Kind.INTERRUPTION)
        ),
        stages = listOf(
            SleepStageSegment(SleepStage.LIGHT, startOffset = 0.seconds, duration = 40.minutes),
            SleepStageSegment(SleepStage.DEEP, startOffset = 40.minutes, duration = 25.minutes)
        )
    ).copy(averageDb = -48.5, peakDb = -12.25, endReason = Night.EndReason.LOW_BATTERY)

    @Test
    fun `a night round-trips with its events, bursts, gaps and stages`() {
        val record = NightWithEvents(night.toEntity(night.summary(), "2-x"), night.events.map { it.toEntity(night.id) })

        assertEquals(night.copy(events = night.events.sortedBy { it.start }), record.toDomain())
    }

    @Test
    fun `the summary round-trips through the night's row`() {
        val summary = night.summary()

        assertEquals(summary, night.toEntity(summary, "2-x").toSummary())
    }

    @Test
    fun `a night without events has no loudest intensity`() {
        val empty = Sample.night()
        val summary = empty.summary()

        assertEquals(null, empty.toEntity(summary, "2-x").toSummary().loudestIntensity)
        assertEquals(empty, NightWithEvents(empty.toEntity(summary, "2-x"), emptyList()).toDomain())
    }
}
