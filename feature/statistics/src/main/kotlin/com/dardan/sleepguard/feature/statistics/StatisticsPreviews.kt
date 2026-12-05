package com.dardan.sleepguard.feature.statistics

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.dardan.sleepguard.core.designsystem.SleepGuardPalette
import com.dardan.sleepguard.core.designsystem.SleepGuardTheme
import com.dardan.sleepguard.core.domain.model.NightId
import com.dardan.sleepguard.core.domain.model.NightSummary
import com.dardan.sleepguard.core.domain.model.SnoreIntensity
import com.dardan.sleepguard.core.domain.rules.CalendarMonth
import com.dardan.sleepguard.core.domain.rules.NightDashboard
import com.dardan.sleepguard.core.domain.rules.NightDay
import com.dardan.sleepguard.core.domain.rules.NightDayStats
import com.dardan.sleepguard.core.domain.rules.NightPeriod
import com.dardan.sleepguard.core.domain.rules.ScoreTrend
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneOffset
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes
import kotlin.time.toJavaDuration

private val zone = ZoneOffset.UTC
private val now = Instant.parse("2026-12-03T08:00:00Z")
private val levels = listOf(SnoreIntensity.LIGHT, SnoreIntensity.LOUD, null, SnoreIntensity.EPIC, SnoreIntensity.QUIET)

/** Nine nights before [now], one a day, scores and snoring varying. */
private val nights = (1..9).map { daysAgo ->
    val start = now.minus((daysAgo * 24 - 14).hours.toJavaDuration())
    NightSummary(
        id = NightId("n$daysAgo"),
        start = start,
        end = start.plus((7.hours + (daysAgo * 9).minutes).toJavaDuration()),
        score = 50 + daysAgo * 37 % 50,
        snoringDuration = (daysAgo * 13 % 60).minutes,
        eventCount = daysAgo * 3 % 11,
        loudestIntensity = levels[daysAgo % levels.size]
    )
}

@Composable
private fun Frame(content: @Composable () -> Unit) {
    SleepGuardTheme(SleepGuardPalette) {
        Box(Modifier.background(SleepGuardTheme.palette.bgPrimary)) { content() }
    }
}

private val noActions = StatisticsActions({}, {}, {}, {}, {}, {})

@Preview(heightDp = 900)
@Composable
private fun DashboardPreview() = Frame {
    val dashboard = checkNotNull(NightDashboard.make(nights, now, zone))
    StatisticsScreen(
        StatisticsUiState.Loaded(
            dashboard,
            dashboard.week(now, zone),
            NightDay.days(dashboard.recent, zone),
            zone,
            showsProfilePrompt = true
        ),
        noActions
    )
}

@Preview
@Composable
private fun EmptyDashboardPreview() = Frame { StatisticsScreen(StatisticsUiState.Empty, noActions) }

@Preview(heightDp = 800)
@Composable
private fun TrendsPreview() = Frame {
    val period = NightPeriod.lastDays(TrendsRange.WEEK.days, nights, now, zone)
    TrendsScreen(TrendsUiState.Loaded(TrendsRange.WEEK, period, NightDay.days(period.nights, zone)), {}, {})
}

@Preview(heightDp = 900)
@Composable
private fun CalendarPreview() = Frame {
    val day = LocalDate.of(2026, 12, 1)
    CalendarScreen(
        CalendarUiState.Loaded(
            CalendarMonth.of(YearMonth.of(2026, 12), nights, zone),
            day,
            CalendarMonth.nightOn(day, nights, zone),
            nights,
            zone
        ),
        CalendarActions({}, {}, {}, {}, {}, {})
    )
}

@Preview(heightDp = 1100)
@Composable
private fun LastSevenNightsPreview() = Frame {
    LastSevenNightsScreen(
        LastSevenNightsUiState.Loaded(NightDayStats.recent(nights, zone), ScoreTrend(diff = 6)),
        {},
        {}
    )
}
