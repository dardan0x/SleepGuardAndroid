package com.dardan.sleepguard.core.domain.rules

import com.dardan.sleepguard.core.domain.model.Night
import com.dardan.sleepguard.core.domain.model.NightEpisode
import com.dardan.sleepguard.core.domain.model.NightEvent
import com.dardan.sleepguard.core.domain.model.NightSummary
import com.dardan.sleepguard.core.domain.model.RecordingGap
import com.dardan.sleepguard.core.domain.model.SnoreIntensity
import com.dardan.sleepguard.core.domain.model.SoundCategory
import com.dardan.sleepguard.core.domain.model.StageStats
import kotlin.time.Duration
import kotlin.time.toJavaDuration

/*
 * What a night adds up to: snoring time, events, stages, score inputs, summary.
 * Pure functions of the night's values, ported from SleepCore's `Night+Metrics`;
 * the formula itself is SleepScore.
 */

private fun List<NightEvent>.totalEventTime(): Duration = fold(Duration.ZERO) { sum, event -> sum + event.duration }

private fun List<RecordingGap>.totalGapTime(): Duration = fold(Duration.ZERO) { sum, gap -> sum + gap.duration }

/**
 * Snoring time used by the score: snoring events' spans, plus recording gaps
 * where snoring resumed if events don't already span them.
 *
 * A melody pause doesn't prove snoring continued, so only gaps marked
 * `snoringResumed` count. Events recorded by current detection span their gaps;
 * a gap no event covers (older recordings) is added on top.
 */
public val Night.snoringDuration: Duration
    get() {
        val snoring = events.filter { it.category == SoundCategory.SNORING }
        val eventTime = snoring.totalEventTime()
        val countableGaps = recordingGaps.filter { it.kind == RecordingGap.Kind.MELODY && it.snoringResumed }
        val gapTime = countableGaps.totalGapTime()
        if (!gapTime.isPositive()) return eventTime
        val hasUncoveredGap = countableGaps.any { gap ->
            val gapStart = start.plus(gap.startOffset.toJavaDuration())
            val gapEnd = gapStart.plus(gap.duration.toJavaDuration())
            snoring.none { !it.start.isAfter(gapStart) && !it.end.isBefore(gapEnd) }
        }
        return eventTime + if (hasUncoveredGap) gapTime else Duration.ZERO
    }

/** Total recording-gap time (microphone paused, any reason). */
public val Night.gapsDuration: Duration get() = recordingGaps.totalGapTime()

/** Time the Snore Interrupter paused the microphone. */
public val Night.melodyGapsDuration: Duration
    get() = recordingGaps.filter { it.kind == RecordingGap.Kind.MELODY }.totalGapTime()

/** Time capture was interrupted (a call, another app): nothing was measured. */
public val Night.interruptionDuration: Duration
    get() = recordingGaps.filter { it.kind == RecordingGap.Kind.INTERRUPTION }.totalGapTime()

public val Night.sleepTalkingEvents: List<NightEvent>
    get() = events.filter { it.category == SoundCategory.SLEEP_TALKING }

public val Night.sleepTalkingDuration: Duration get() = sleepTalkingEvents.totalEventTime()

public val Night.displayableEpisodes: List<NightEpisode> get() = SnoringEpisodes.displayable(events)

/** Displayable snoring episodes plus every non-snoring event. */
public val Night.eventCount: Int
    get() = displayableEpisodes.size + events.count { it.category != SoundCategory.SNORING }

/** Stage percentages, or `null` without stage data. */
public val Night.stageStats: StageStats? get() = StageStats.from(sleepStages)

/** The loudest intensity of any event (every category); `null` without events. */
public val Night.loudestIntensity: SnoreIntensity? get() = events.maxOfOrNull { it.intensity }

/**
 * The formula's inputs. Intensity uses measured sound (bursts), not event spans:
 * there is no intensity data during melody gaps.
 */
public val Night.scoreInputs: SleepInputs
    get() {
        val snoringByIntensity = events
            .filter { it.category == SoundCategory.SNORING }
            .groupBy { it.intensity }
            .mapValues { (_, list) -> list.fold(Duration.ZERO) { sum, event -> sum + event.measuredDuration } }
        return SleepInputs(
            totalDuration = duration,
            unmeasuredDuration = interruptionDuration,
            snoringDuration = snoringDuration,
            snoringEpisodeCount = displayableEpisodes.size,
            quietSnoring = snoringByIntensity[SnoreIntensity.QUIET] ?: Duration.ZERO,
            lightSnoring = snoringByIntensity[SnoreIntensity.LIGHT] ?: Duration.ZERO,
            loudSnoring = snoringByIntensity[SnoreIntensity.LOUD] ?: Duration.ZERO,
            epicSnoring = snoringByIntensity[SnoreIntensity.EPIC] ?: Duration.ZERO,
            sleepTalkingCount = sleepTalkingEvents.size,
            sleepTalkingDuration = sleepTalkingDuration,
            stages = stageStats
        )
    }

public fun Night.score(config: SleepScoreConfig = SleepScoreConfig.Default): Int =
    SleepScore.compute(scoreInputs, config)

/** The row a list shows, computed once when the night is saved. */
public fun Night.summary(config: SleepScoreConfig = SleepScoreConfig.Default): NightSummary = NightSummary(
    id = id,
    start = start,
    end = end,
    score = score(config),
    snoringDuration = snoringDuration,
    eventCount = eventCount,
    loudestIntensity = loudestIntensity
)
