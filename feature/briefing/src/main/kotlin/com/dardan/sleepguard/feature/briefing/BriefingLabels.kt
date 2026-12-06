package com.dardan.sleepguard.feature.briefing

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.dardan.sleepguard.core.domain.briefing.BriefingStat
import com.dardan.sleepguard.core.domain.briefing.BriefingSurvey
import com.dardan.sleepguard.core.domain.briefing.LifestyleChip

@StringRes
internal fun label(label: BriefingStat.Label): Int = when (label) {
    BriefingStat.Label.SLEEP -> R.string.briefing_stat_sleep
    BriefingStat.Label.SNORING -> R.string.briefing_stat_snoring
    BriefingStat.Label.SCORE -> R.string.briefing_stat_score
    BriefingStat.Label.LAST_NIGHT -> R.string.briefing_stat_last_night
    BriefingStat.Label.LAST_TIME -> R.string.briefing_stat_last_time
    BriefingStat.Label.WEEKLY_AVERAGE -> R.string.briefing_stat_weekly_average
    BriefingStat.Label.TREND -> R.string.briefing_stat_trend
}

/** iOS's icon for each label: a bed, a waveform, a star, and bars for the comparisons. */
@DrawableRes
internal fun icon(label: BriefingStat.Label): Int = when (label) {
    BriefingStat.Label.SLEEP -> R.drawable.ic_briefing_stat_sleep
    BriefingStat.Label.SNORING -> R.drawable.ic_briefing_stat_snoring
    BriefingStat.Label.SCORE -> R.drawable.ic_briefing_stat_score
    else -> R.drawable.ic_briefing_stat_chart
}

/** "7h 30m", "12m", "82", "+12m" / "-4m", "+6" / "-3" (a rise carries its sign). */
internal fun valueLine(value: BriefingStat.Value): Line = when (value) {
    is BriefingStat.Value.Length -> durationLine(value.duration)

    is BriefingStat.Value.Minutes -> Line(R.string.briefing_value_minutes, value.minutes)

    is BriefingStat.Value.Points -> Line(R.string.briefing_value_points, value.points)

    is BriefingStat.Value.MinutesChange -> Line(
        if (value.minutes > 0) R.string.briefing_value_minutes_rise else R.string.briefing_value_minutes,
        value.minutes
    )

    is BriefingStat.Value.PointsChange -> Line(
        if (value.points > 0) R.string.briefing_value_points_rise else R.string.briefing_value_points,
        value.points
    )
}

@StringRes
internal fun chipLabel(chip: LifestyleChip): Int = when (chip) {
    LifestyleChip.EXERCISED -> R.string.briefing_chip_exercised
    LifestyleChip.LESS_CAFFEINE -> R.string.briefing_chip_less_caffeine
    LifestyleChip.NO_ALCOHOL -> R.string.briefing_chip_no_alcohol
    LifestyleChip.SLEPT_EARLIER -> R.string.briefing_chip_slept_earlier
    LifestyleChip.LESS_STRESS -> R.string.briefing_chip_less_stress
    LifestyleChip.LATE_CAFFEINE -> R.string.briefing_chip_late_caffeine
    LifestyleChip.ALCOHOL -> R.string.briefing_chip_alcohol
    LifestyleChip.STRESSFUL_DAY -> R.string.briefing_chip_stressful_day
    LifestyleChip.LATE_MEAL -> R.string.briefing_chip_late_meal
    LifestyleChip.SCREENS_IN_BED -> R.string.briefing_chip_screens_in_bed
}

/** After a better night, what went right; after a worse one, what was unusual. */
@StringRes
internal fun surveyTitle(survey: BriefingSurvey): Int =
    if (survey.isPositive) R.string.briefing_survey_positive_title else R.string.briefing_survey_negative_title
