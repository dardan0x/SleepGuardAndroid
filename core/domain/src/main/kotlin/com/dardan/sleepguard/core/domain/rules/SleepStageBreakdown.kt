package com.dardan.sleepguard.core.domain.rules

import com.dardan.sleepguard.core.domain.model.SleepStage
import com.dardan.sleepguard.core.domain.model.SleepStageSegment
import com.dardan.sleepguard.core.domain.model.StageStats
import kotlin.time.Duration

/** How a stage's share compares with its target. */
public enum class StageStatus { GOOD, LOW, HIGH }

/**
 * A night's sleep stages as the stage views show them: time and share per stage, and how each
 * share compares with the score's targets. Ported from SleepCore's `SleepStageBreakdown`.
 */
public class SleepStageBreakdown private constructor(
    public val segments: List<SleepStageSegment>,
    public val stats: StageStats
) {
    public fun duration(stage: SleepStage): Duration = segments
        .filter { it.stage == stage }
        .fold(Duration.ZERO) { sum, segment -> sum + segment.duration }

    public fun percent(stage: SleepStage): Double = when (stage) {
        SleepStage.AWAKE -> stats.awakePct
        SleepStage.REM -> stats.remPct
        SleepStage.LIGHT -> stats.lightPct
        SleepStage.DEEP -> stats.deepPct
    }

    public fun status(stage: SleepStage, config: SleepScoreConfig = SleepScoreConfig.Default): StageStatus {
        val pct = percent(stage)
        return when (stage) {
            SleepStage.DEEP -> if (pct >= config.deepPctTarget) StageStatus.GOOD else StageStatus.LOW

            SleepStage.REM -> if (pct >= config.remPctTarget) StageStatus.GOOD else StageStatus.LOW

            SleepStage.AWAKE -> if (pct <= config.awakePctTarget) StageStatus.GOOD else StageStatus.HIGH

            SleepStage.LIGHT -> when {
                pct > LIGHT_RANGE.endInclusive -> StageStatus.HIGH
                pct < LIGHT_RANGE.start -> StageStatus.LOW
                else -> StageStatus.GOOD
            }
        }
    }

    /** The points the score loses for these stages. */
    public fun penalty(config: SleepScoreConfig = SleepScoreConfig.Default): Int =
        SleepScore.stagePenalty(stats, config)

    override fun equals(other: Any?): Boolean = other is SleepStageBreakdown && other.segments == segments

    override fun hashCode(): Int = segments.hashCode()

    public companion object {
        /** Light sleep is good between these shares (percent). The other targets are the score's. */
        public val LIGHT_RANGE: ClosedFloatingPointRange<Double> = 40.0..60.0

        /** Awake at the top, deep at the bottom: the hypnogram's rows and the stage cards' order. */
        public val CHART_ORDER: List<SleepStage> =
            listOf(SleepStage.AWAKE, SleepStage.REM, SleepStage.LIGHT, SleepStage.DEEP)

        /** `null` when the segments add up to no time. */
        public fun of(segments: List<SleepStageSegment>): SleepStageBreakdown? =
            StageStats.from(segments)?.let { SleepStageBreakdown(segments, it) }
    }
}
