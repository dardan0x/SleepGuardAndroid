package com.dardan.sleepguard.core.domain.briefing

import kotlin.time.Duration

/**
 * The morning briefing, as values: the screen turns each into text (SleepCore's `Briefing`).
 * Built by [BriefingEngine] from the recent nights, the profile and the lifestyle logs.
 */
public data class Briefing(
    val greeting: BriefingGreeting,
    val headline: BriefingHeadline,
    val stats: List<BriefingStat>,
    /** One or two sentences (a comparison, then a goal shortfall), in order. */
    val insight: List<BriefingInsight>,
    /** How the latest night compares; the closing quote follows from it. */
    val trend: BriefingTrend,
    /** The profile is under half complete: suggest finishing it. */
    val profileNudge: Boolean,
    /** "What did you do differently?", once per night. */
    val survey: BriefingSurvey?
)

/** The time of day the briefing is read at. */
public enum class DayPart {
    MORNING,
    AFTERNOON,
    EVENING,
    NIGHT;

    public companion object {
        private const val MORNING_FROM = 5
        private const val AFTERNOON_FROM = 12
        private const val EVENING_FROM = 18
        private const val NIGHT_FROM = 23

        /** 5–11 morning, 12–17 afternoon, 18–22 evening, else night (SleepGuard's hours). */
        public fun of(hour: Int): DayPart = when (hour) {
            in MORNING_FROM until AFTERNOON_FROM -> MORNING
            in AFTERNOON_FROM until EVENING_FROM -> AFTERNOON
            in EVENING_FROM until NIGHT_FROM -> EVENING
            else -> NIGHT
        }
    }
}

/** [name]: the profile's first name, when it has one. */
public data class BriefingGreeting(val part: DayPart, val name: String?)

/** How the latest night compares with the ones before it. */
public sealed interface BriefingTrend {
    public data object Improving : BriefingTrend

    public data object Declining : BriefingTrend

    public data object Steady : BriefingTrend

    public data object FirstNight : BriefingTrend

    public data object NoData : BriefingTrend

    public data class ReturningAfterGap(val days: Int) : BriefingTrend
}

/** The opening line. `isLastNight`: the night started yesterday ("last night"), otherwise "last time". */
public sealed interface BriefingHeadline {
    public data object Welcome : BriefingHeadline

    public data class Quiet(val duration: Duration, val isLastNight: Boolean) : BriefingHeadline

    public data class Normal(
        val duration: Duration,
        val snoringMinutes: Int,
        val score: Int,
        val isLastNight: Boolean
    ) : BriefingHeadline

    public data class WeeklySnoring(val minutes: Int, val averageMinutes: Int, val isLastNight: Boolean) :
        BriefingHeadline

    public data class WeeklyScore(val score: Int, val average: Int, val isLastNight: Boolean) : BriefingHeadline

    public data class WeeklyDuration(val duration: Duration, val average: Duration, val isLastNight: Boolean) :
        BriefingHeadline

    public data class CombinedScoreSnoring(
        val score: Int,
        val averageScore: Int,
        val snoringMinutes: Int,
        val averageSnoringMinutes: Int
    ) : BriefingHeadline

    public data class CombinedDurationScore(
        val duration: Duration,
        val averageDuration: Duration,
        val score: Int,
        val averageScore: Int
    ) : BriefingHeadline
}

/** One labelled number on the recap card. */
public data class BriefingStat(val label: Label, val value: Value) {
    public enum class Label { SLEEP, SNORING, SCORE, LAST_NIGHT, LAST_TIME, WEEKLY_AVERAGE, TREND }

    public sealed interface Value {
        /** "7h 30m". */
        public data class Length(val duration: Duration) : Value

        /** "12m". */
        public data class Minutes(val minutes: Int) : Value

        /** "82". */
        public data class Points(val points: Int) : Value

        /** "+12m" / "-4m". */
        public data class MinutesChange(val minutes: Int) : Value

        /** "+6" / "-3". */
        public data class PointsChange(val points: Int) : Value
    }
}

public sealed interface BriefingInsight {
    public data class Improving(val score: Int, val average: Int) : BriefingInsight

    public data class Declining(val score: Int, val average: Int) : BriefingInsight

    public data class Steady(val average: Int) : BriefingInsight

    /** Averaging [hours]h [minutes]m, [shortMinutes] short of a [targetHours]h goal. */
    public data class GoalShortfall(val hours: Int, val minutes: Int, val shortMinutes: Int, val targetHours: Int) :
        BriefingInsight

    public data class WeeklySnoringUp(val minutes: Int) : BriefingInsight

    public data class WeeklySnoringDown(val minutes: Int) : BriefingInsight

    public data class WeeklyScoreUp(val points: Int) : BriefingInsight

    public data class WeeklyScoreDown(val points: Int) : BriefingInsight

    public data class WeeklyDurationUp(val minutes: Int) : BriefingInsight

    public data class WeeklyDurationDown(val minutes: Int) : BriefingInsight
}

/** The survey after a night: after a better one, what went right; after a worse one, what was unusual. */
public data class BriefingSurvey(val isPositive: Boolean, val chips: List<LifestyleChip>)
