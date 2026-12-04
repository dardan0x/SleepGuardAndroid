package com.dardan.sleepguard.feature.nightdetail

import com.dardan.sleepguard.core.domain.model.SleepStage
import com.dardan.sleepguard.core.domain.model.SleepStageSegment
import com.dardan.sleepguard.core.domain.rules.SleepScoreConfig
import com.dardan.sleepguard.core.domain.rules.SleepStageBreakdown
import com.dardan.sleepguard.core.domain.rules.StageStatus
import java.time.Instant
import java.time.ZoneId
import java.time.temporal.ChronoUnit
import java.util.Locale
import kotlin.math.roundToInt
import kotlin.time.Duration
import kotlin.time.toJavaDuration

/** The sleep-stages card and its info sheet, ready to draw (iOS's `SleepStagesCard` and sheet). */
public data class SleepStagesCard(
    val start: Instant,
    /** The night's, so the hypnogram spans it. */
    val duration: Duration,
    val segments: List<SleepStageSegment>,
    /** Awake, REM, light, deep: the hypnogram's rows and the sheet's cards. */
    val stages: List<StageRow>,
    /** Points the score loses for these stages; 0 for none. */
    val penalty: Int,
    /** Deep, REM and awake against the score's targets. */
    val targets: List<StageTarget>
) {
    public fun row(stage: SleepStage): StageRow = stages.first { it.stage == stage }

    public fun percent(stage: SleepStage): Int = row(stage).percent
}

/** One stage's time and share (rounded percent), and how the share compares with its target. */
public data class StageRow(val stage: SleepStage, val duration: Duration, val percent: Int, val status: StageStatus)

/**
 * A stage's share against its target, as a bar: [fill] and [marker] are fractions of the bar's
 * width, which leaves some room past the larger of the two.
 */
public data class StageTarget(
    val stage: SleepStage,
    val percent: Int,
    val isGood: Boolean,
    val fill: Float,
    val marker: Float
)

/** The card for a night's [segments]; `null` when they add up to no time (no card). */
internal fun sleepStagesCard(
    segments: List<SleepStageSegment>,
    start: Instant,
    duration: Duration,
    config: SleepScoreConfig
): SleepStagesCard? {
    val breakdown = SleepStageBreakdown.of(segments) ?: return null
    fun target(stage: SleepStage, target: Double, isMinimum: Boolean): StageTarget {
        val value = breakdown.percent(stage)
        val scale = barScale(value, target, isMinimum)
        return StageTarget(
            stage = stage,
            percent = value.roundToInt(),
            isGood = if (isMinimum) value >= target else value <= target,
            fill = (value.coerceIn(0.0, scale) / scale).toFloat(),
            marker = (target / scale).toFloat()
        )
    }
    return SleepStagesCard(
        start = start,
        duration = duration,
        segments = breakdown.segments,
        stages = SleepStageBreakdown.CHART_ORDER.map {
            StageRow(it, breakdown.duration(it), breakdown.percent(it).roundToInt(), breakdown.status(it, config))
        },
        penalty = breakdown.penalty(config),
        targets = listOf(
            target(SleepStage.DEEP, config.deepPctTarget, isMinimum = true),
            target(SleepStage.REM, config.remPctTarget, isMinimum = true),
            target(SleepStage.AWAKE, config.awakePctTarget, isMinimum = false)
        )
    )
}

/** The bar's full width in percent: some room past the larger of value and target. */
internal fun barScale(value: Double, target: Double, isMinimum: Boolean): Double =
    maxOf(maxOf(value, target) * if (isMinimum) MINIMUM_ROOM else MAXIMUM_ROOM, 1.0)

/** A full hour inside the night: its "HH" label and where it falls (0…1). */
internal data class HourMarker(val label: String, val ratio: Float)

/** Each full hour inside the night, in [zone]. */
internal fun hourMarkers(start: Instant, duration: Duration, zone: ZoneId): List<HourMarker> {
    if (!duration.isPositive()) return emptyList()
    val end = start.plus(duration.toJavaDuration())
    val total = duration.inWholeSeconds.toFloat()
    return generateSequence(start.atZone(zone).truncatedTo(ChronoUnit.HOURS).plusHours(1)) { it.plusHours(1) }
        .takeWhile { it.toInstant().isBefore(end) }
        .map {
            val offset = java.time.Duration.between(start, it.toInstant()).seconds
            HourMarker(String.format(Locale.ROOT, "%02d", it.hour), offset / total)
        }
        .toList()
}

private const val MINIMUM_ROOM = 1.2
private const val MAXIMUM_ROOM = 1.5
