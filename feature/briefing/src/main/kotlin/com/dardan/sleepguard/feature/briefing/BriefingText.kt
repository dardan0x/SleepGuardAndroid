package com.dardan.sleepguard.feature.briefing

import androidx.annotation.PluralsRes
import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import com.dardan.sleepguard.core.domain.briefing.BriefingGreeting
import com.dardan.sleepguard.core.domain.briefing.BriefingHeadline
import com.dardan.sleepguard.core.domain.briefing.BriefingInsight
import com.dardan.sleepguard.core.domain.briefing.BriefingTrend
import com.dardan.sleepguard.core.domain.briefing.DayPart
import kotlin.time.Duration

/**
 * A string resource and its arguments; an argument may itself be a [Line] ("7h 30m" inside a
 * sentence). With a [quantity], [id] names plurals. Built by the pure functions below (iOS's
 * `BriefingText`), read in composition.
 */
internal data class Line(val id: Int, val args: List<Any> = emptyList(), val quantity: Int? = null) {
    constructor(@StringRes id: Int, vararg args: Any) : this(id, args.toList())

    companion object {
        /** [id] names plurals; [count] picks the form and is the one argument. */
        fun plural(@PluralsRes id: Int, count: Int): Line = Line(id, listOf(count), quantity = count)
    }

    @Composable
    fun text(): String {
        val resolved = args.map { if (it is Line) it.text() else it }.toTypedArray()
        return quantity?.let { pluralStringResource(id, it, *resolved) } ?: stringResource(id, *resolved)
    }
}

private const val MINUTES_PER_HOUR = 60

/** "7h 30m", or "45m" under an hour. */
internal fun durationLine(duration: Duration): Line {
    val minutes = duration.inWholeMinutes
    val hours = minutes / MINUTES_PER_HOUR
    return if (hours > 0) {
        Line(R.string.briefing_duration_hours, hours, minutes % MINUTES_PER_HOUR)
    } else {
        Line(R.string.briefing_duration_minutes, minutes)
    }
}

internal fun greetingLine(greeting: BriefingGreeting): Line {
    val (named, plain) = when (greeting.part) {
        DayPart.MORNING -> R.string.briefing_greeting_morning_name to R.string.briefing_greeting_morning
        DayPart.AFTERNOON -> R.string.briefing_greeting_afternoon_name to R.string.briefing_greeting_afternoon
        DayPart.EVENING -> R.string.briefing_greeting_evening_name to R.string.briefing_greeting_evening
        DayPart.NIGHT -> R.string.briefing_greeting_night_name to R.string.briefing_greeting_night
    }
    return greeting.name?.let { Line(named, it) } ?: Line(plain)
}

/** "Last night" when [isLastNight], otherwise "last time". */
private fun Line.Companion.pick(isLastNight: Boolean, @StringRes lastNight: Int, @StringRes lastTime: Int): Int =
    if (isLastNight) lastNight else lastTime

internal fun headlineLine(headline: BriefingHeadline): Line = when (headline) {
    BriefingHeadline.Welcome -> Line(R.string.briefing_headline_welcome)

    is BriefingHeadline.Quiet -> Line(
        Line.pick(headline.isLastNight, R.string.briefing_headline_quiet, R.string.briefing_headline_quiet_last_time),
        durationLine(headline.duration)
    )

    is BriefingHeadline.Normal -> Line(
        Line.pick(headline.isLastNight, R.string.briefing_headline_normal, R.string.briefing_headline_normal_last_time),
        durationLine(headline.duration),
        headline.snoringMinutes,
        headline.score
    )

    is BriefingHeadline.WeeklySnoring -> Line(
        Line.pick(
            headline.isLastNight,
            R.string.briefing_headline_weekly_snoring,
            R.string.briefing_headline_weekly_snoring_last_time
        ),
        headline.minutes,
        headline.averageMinutes
    )

    is BriefingHeadline.WeeklyScore -> Line(
        Line.pick(
            headline.isLastNight,
            R.string.briefing_headline_weekly_score,
            R.string.briefing_headline_weekly_score_last_time
        ),
        headline.score,
        headline.average
    )

    is BriefingHeadline.WeeklyDuration -> Line(
        Line.pick(
            headline.isLastNight,
            R.string.briefing_headline_weekly_duration,
            R.string.briefing_headline_weekly_duration_last_time
        ),
        durationLine(headline.duration),
        durationLine(headline.average)
    )

    is BriefingHeadline.CombinedScoreSnoring -> Line(
        R.string.briefing_headline_combined_score_snoring,
        headline.score,
        headline.averageScore,
        headline.snoringMinutes,
        headline.averageSnoringMinutes
    )

    is BriefingHeadline.CombinedDurationScore -> Line(
        R.string.briefing_headline_combined_duration_score,
        durationLine(headline.duration),
        durationLine(headline.averageDuration),
        headline.score,
        headline.averageScore
    )
}

/** The insight's sentences, in order; the card joins them with a space. */
internal fun insightLine(insight: BriefingInsight): Line = when (insight) {
    is BriefingInsight.Improving -> Line(R.string.briefing_insight_improving, insight.score, insight.average)

    is BriefingInsight.Declining -> Line(R.string.briefing_insight_declining, insight.score, insight.average)

    is BriefingInsight.Steady -> Line(R.string.briefing_insight_steady, insight.average)

    is BriefingInsight.GoalShortfall -> Line(
        R.string.briefing_insight_goal_shortfall,
        insight.hours,
        insight.minutes,
        insight.shortMinutes,
        insight.targetHours
    )

    is BriefingInsight.WeeklySnoringUp -> Line(R.string.briefing_insight_weekly_snoring_up, insight.minutes)

    is BriefingInsight.WeeklySnoringDown -> Line(R.string.briefing_insight_weekly_snoring_down, insight.minutes)

    is BriefingInsight.WeeklyScoreUp -> Line.plural(R.plurals.briefing_insight_weekly_score_up, insight.points)

    is BriefingInsight.WeeklyScoreDown -> Line.plural(R.plurals.briefing_insight_weekly_score_down, insight.points)

    is BriefingInsight.WeeklyDurationUp -> Line(R.string.briefing_insight_weekly_duration_up, insight.minutes)

    is BriefingInsight.WeeklyDurationDown -> Line(R.string.briefing_insight_weekly_duration_down, insight.minutes)
}

/** The closing line for how the night compares. */
@StringRes
internal fun quote(trend: BriefingTrend): Int = when (trend) {
    BriefingTrend.Improving -> R.string.briefing_quote_improving
    BriefingTrend.Declining -> R.string.briefing_quote_declining
    BriefingTrend.Steady -> R.string.briefing_quote_steady
    BriefingTrend.FirstNight -> R.string.briefing_quote_first_night
    BriefingTrend.NoData -> R.string.briefing_quote_no_data
    is BriefingTrend.ReturningAfterGap -> R.string.briefing_quote_returning
}
