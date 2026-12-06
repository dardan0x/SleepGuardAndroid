package com.dardan.sleepguard.feature.briefing

import com.dardan.sleepguard.core.domain.briefing.BriefingGreeting
import com.dardan.sleepguard.core.domain.briefing.BriefingHeadline
import com.dardan.sleepguard.core.domain.briefing.BriefingInsight
import com.dardan.sleepguard.core.domain.briefing.BriefingStat
import com.dardan.sleepguard.core.domain.briefing.DayPart
import kotlin.test.assertEquals
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes
import org.junit.Test

/** The values become iOS's sentences: the right string and its arguments, in order. */
class BriefingTextTest {
    @Test
    fun `durations read as hours and minutes, or minutes under an hour`() {
        assertEquals(Line(R.string.briefing_duration_hours, 7L, 30L), durationLine(7.hours + 30.minutes))
        assertEquals(Line(R.string.briefing_duration_minutes, 45L), durationLine(45.minutes))
    }

    @Test
    fun `a greeting uses the name when there is one`() {
        assertEquals(Line(R.string.briefing_greeting_night), greetingLine(BriefingGreeting(DayPart.NIGHT, null)))
        assertEquals(
            Line(R.string.briefing_greeting_morning_name, "Alex"),
            greetingLine(BriefingGreeting(DayPart.MORNING, "Alex"))
        )
    }

    @Test
    fun `a headline says last night or last time`() {
        assertEquals(
            Line(R.string.briefing_headline_normal, durationLine(8.hours), 30, 82),
            headlineLine(BriefingHeadline.Normal(8.hours, 30, 82, isLastNight = true))
        )
        assertEquals(
            Line(R.string.briefing_headline_weekly_score_last_time, 82, 75),
            headlineLine(BriefingHeadline.WeeklyScore(82, 75, isLastNight = false))
        )
    }

    @Test
    fun `a rise carries its sign, a fall its own`() {
        assertEquals(Line(R.string.briefing_value_minutes_rise, 12), valueLine(BriefingStat.Value.MinutesChange(12)))
        assertEquals(Line(R.string.briefing_value_minutes, -4), valueLine(BriefingStat.Value.MinutesChange(-4)))
        assertEquals(Line(R.string.briefing_value_points_rise, 6), valueLine(BriefingStat.Value.PointsChange(6)))
        assertEquals(Line(R.string.briefing_value_points, 0), valueLine(BriefingStat.Value.PointsChange(0)))
    }

    @Test
    fun `the shortfall keeps the order of its numbers`() {
        assertEquals(
            Line(R.string.briefing_insight_goal_shortfall, 5, 0, 180, 8),
            insightLine(BriefingInsight.GoalShortfall(5, 0, 180, 8))
        )
    }

    @Test
    fun `a stat's icon is iOS's for its label, a chart for the comparisons`() {
        assertEquals(R.drawable.ic_briefing_stat_sleep, icon(BriefingStat.Label.SLEEP))
        assertEquals(R.drawable.ic_briefing_stat_snoring, icon(BriefingStat.Label.SNORING))
        assertEquals(R.drawable.ic_briefing_stat_score, icon(BriefingStat.Label.SCORE))
        listOf(
            BriefingStat.Label.LAST_NIGHT,
            BriefingStat.Label.LAST_TIME,
            BriefingStat.Label.WEEKLY_AVERAGE,
            BriefingStat.Label.TREND
        ).forEach { assertEquals(R.drawable.ic_briefing_stat_chart, icon(it), "$it") }
    }
}
