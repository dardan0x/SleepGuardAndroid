package com.dardan.sleepguard.core.domain.model

import kotlin.time.Duration

public enum class SleepStage { AWAKE, REM, LIGHT, DEEP }

/** One stretch of a sleep stage, as an offset from the night's start. */
public data class SleepStageSegment(val stage: SleepStage, val startOffset: Duration, val duration: Duration)

/** Share of the staged time in each sleep stage, in percent (0…100). */
public data class StageStats(val awakePct: Double, val remPct: Double, val lightPct: Double, val deepPct: Double) {
    public companion object {
        private const val PERCENT = 100.0

        /** Each stage's share of the staged time; `null` when the segments add up to no time. */
        public fun from(segments: List<SleepStageSegment>): StageStats? {
            val total = segments.fold(Duration.ZERO) { sum, segment -> sum + segment.duration }
            if (!total.isPositive()) return null
            fun percent(stage: SleepStage): Double = segments
                .filter { it.stage == stage }
                .fold(Duration.ZERO) { sum, segment -> sum + segment.duration } / total * PERCENT
            return StageStats(
                awakePct = percent(SleepStage.AWAKE),
                remPct = percent(SleepStage.REM),
                lightPct = percent(SleepStage.LIGHT),
                deepPct = percent(SleepStage.DEEP)
            )
        }
    }
}
