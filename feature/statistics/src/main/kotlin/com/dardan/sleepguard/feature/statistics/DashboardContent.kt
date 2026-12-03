package com.dardan.sleepguard.feature.statistics

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.dardan.sleepguard.core.designsystem.Bar
import com.dardan.sleepguard.core.designsystem.BarChart
import com.dardan.sleepguard.core.designsystem.NightStatsGrid
import com.dardan.sleepguard.core.designsystem.ScoreGauge
import com.dardan.sleepguard.core.designsystem.SleepGuardTheme
import com.dardan.sleepguard.core.designsystem.Spacing
import com.dardan.sleepguard.core.designsystem.WeekStrip
import com.dardan.sleepguard.core.designsystem.WeekStripDay
import com.dardan.sleepguard.core.domain.rules.NightDashboard

/** This week, the latest day's score, the latest night's stats, and the last seven nights. */
@Composable
internal fun ColumnScope.DashboardContent(state: StatisticsUiState.Loaded, actions: StatisticsActions) {
    val palette = SleepGuardTheme.palette
    val latest = state.dashboard.latest
    SectionHeader(
        stringResource(R.string.statistics_this_week),
        stringResource(R.string.statistics_view_month),
        actions.onShowTrends
    )
    WeekStrip(weekDays(state.week))
    ScoreGauge(state.dashboard.dayScore, Modifier.align(Alignment.CenterHorizontally))
    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            summaryLabel(state.dashboard),
            color = palette.textTertiary,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold
        )
        val date = rememberDateFormat(Skeleton.MONTH_DAY)
        val time = rememberTimeFormat()
        Text(
            stringResource(
                R.string.statistics_date_and_times,
                date.format(latest.start.atZone(state.zone)),
                time.format(latest.start.atZone(state.zone)),
                time.format(latest.end.atZone(state.zone))
            ),
            color = palette.textSecondary,
            fontSize = 15.sp
        )
    }
    NightStatsGrid(latest.duration, latest.snoringShare, latest.snoringDuration, latest.eventCount)
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            stringResource(R.string.statistics_last_seven_nights),
            color = palette.textPrimary,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.weight(1f).semantics { heading() }
        )
        TextButton(onClick = actions.onShowLastSevenNights) { Text(stringResource(R.string.statistics_see_all)) }
    }
    val narrow = rememberDateFormat(Skeleton.WEEKDAY_NARROW)
    val long = rememberDateFormat(Skeleton.WEEKDAY_LONG)
    BarChart(
        state.chartDays.map { day ->
            Bar(
                label = narrow.format(day.date),
                value = day.averageScore,
                color = palette.scoreColor(day.averageScore),
                description = long.format(day.date),
                valueDescription = stringResource(R.string.statistics_score_out_of_100, day.averageScore)
            )
        }
    )
}

/** "THIS WEEK" with a link on the right. */
@Composable
private fun SectionHeader(title: String, link: String, onLink: () -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(
            title,
            color = SleepGuardTheme.palette.textTertiary,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.weight(1f).semantics { heading() }
        )
        TextButton(onClick = onLink) { Text(link) }
    }
}

@Composable
private fun weekDays(week: List<NightDashboard.WeekDay>): List<WeekStripDay> {
    val palette = SleepGuardTheme.palette
    val short = rememberDateFormat(Skeleton.WEEKDAY_SHORT)
    val day = rememberDateFormat(Skeleton.DAY)
    val spoken = rememberDateFormat(Skeleton.WEEKDAY_LONG_DATE)
    val locale = currentLocale()
    return week.map {
        val date = spoken.format(it.date)
        WeekStripDay(
            weekday = short.format(it.date).uppercase(locale),
            day = day.format(it.date),
            dot = it.snoringLevel?.let(palette::snoringColor),
            isToday = it.isToday,
            description =
                it.snoringLevel?.let { level ->
                    stringResource(R.string.statistics_and, date, stringResource(level.loudness))
                }
                    ?: date
        )
    }
}

/** "LAST NIGHT", "LAST TIME", or "2 RECORDINGS" when the day had several. */
@Composable
private fun summaryLabel(dashboard: NightDashboard): String = when {
    dashboard.dayNightCount > 1 ->
        pluralStringResource(R.plurals.statistics_recordings, dashboard.dayNightCount, dashboard.dayNightCount)

    dashboard.isLastNight -> stringResource(R.string.statistics_last_night)

    else -> stringResource(R.string.statistics_last_time)
}
