package com.dardan.sleepguard.core.testing

import com.dardan.sleepguard.core.domain.model.Night
import com.dardan.sleepguard.core.domain.model.NightEvent
import com.dardan.sleepguard.core.domain.model.NightId
import com.dardan.sleepguard.core.domain.model.RecordingGap
import com.dardan.sleepguard.core.domain.model.SleepStageSegment
import com.dardan.sleepguard.core.domain.model.SnoreBurst
import com.dardan.sleepguard.core.domain.model.SnoreIntensity
import com.dardan.sleepguard.core.domain.model.SoundCategory
import java.time.Instant
import kotlin.time.Duration
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.seconds
import kotlin.time.toJavaDuration

/**
 * Nights for tests, with the defaults of SleepCore's `Sample` fixtures, so a case
 * ported from iOS keeps its numbers. Times are offsets from [start]; nothing
 * reads the clock.
 */
public object Sample {
    /** An event's levels in SleepCore's fixtures, in dBFS. */
    private const val EVENT_AVERAGE_DB = -35.0
    private const val EVENT_PEAK_DB = -25.0

    /** SleepCore's `Date(timeIntervalSinceReferenceDate: 23 * 3600)`. */
    public val start: Instant = Instant.parse("2001-01-01T23:00:00Z")

    public fun at(offset: Duration): Instant = start.plus(offset.toJavaDuration())

    public fun night(
        hours: Double = 8.0,
        events: List<NightEvent> = emptyList(),
        gaps: List<RecordingGap> = emptyList(),
        stages: List<SleepStageSegment> = emptyList(),
        id: NightId = NightId.random(),
        start: Instant = Sample.start
    ): Night = Night(
        id = id,
        start = start,
        end = start.plus(hours.hours.toJavaDuration()),
        events = events,
        recordingGaps = gaps,
        sleepStages = stages
    )

    public fun event(
        at: Duration,
        duration: Duration = 60.seconds,
        intensity: SnoreIntensity = SnoreIntensity.LIGHT,
        category: SoundCategory = SoundCategory.SNORING,
        averageDb: Double = EVENT_AVERAGE_DB,
        peakDb: Double = EVENT_PEAK_DB,
        bursts: List<SnoreBurst> = emptyList(),
        clipFileName: String? = null
    ): NightEvent = NightEvent(
        start = at(at),
        duration = duration,
        category = category,
        intensity = intensity,
        averageDb = averageDb,
        peakDb = peakDb,
        bursts = bursts,
        clipFileName = clipFileName
    )
}
