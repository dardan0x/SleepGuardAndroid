package com.dardan.sleepguard.feature.statistics

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dardan.sleepguard.core.designsystem.Bar
import com.dardan.sleepguard.core.designsystem.BarChart
import com.dardan.sleepguard.core.designsystem.Legend
import com.dardan.sleepguard.core.designsystem.Radii
import com.dardan.sleepguard.core.designsystem.ScoreRow
import com.dardan.sleepguard.core.designsystem.SleepGuardTheme
import com.dardan.sleepguard.core.designsystem.Spacing
import com.dardan.sleepguard.core.designsystem.hoursAndMinutes
import com.dardan.sleepguard.core.domain.model.NightId
import com.dardan.sleepguard.core.domain.rules.NightDayStats
import com.dardan.sleepguard.core.domain.rules.ScoreTrend
import kotlin.time.Duration.Companion.minutes

/** The average score and its trend, snoring per day, four stats, and every day (a tap opens its first night). */
@Composable
internal fun LastSevenNightsScreen(state: LastSevenNightsUiState, onOpenNight: (NightId) -> Unit, onBack: () -> Unit) {
    val title = stringResource(R.string.statistics_last_seven_nights)
    PushedScreen(title, onBack, loading = state !is LastSevenNightsUiState.Loaded) {
        if (state !is LastSevenNightsUiState.Loaded) return@PushedScreen
        val stats = state.stats
        Header(stats, state.trend)
        SnoringDays(stats)
        LastSevenNightsStats(stats)
        SmallCaps(stringResource(R.string.statistics_all_nights))
        val weekday = rememberDateFormat(Skeleton.WEEKDAY_SHORT)
        val date = rememberDateFormat(Skeleton.MONTH_DAY)
        stats.days.asReversed().forEach { day ->
            ScoreRow(
                score = day.averageScore,
                title = weekday.format(day.date),
                subtitle = date.format(day.date),
                onClick = { day.nights.firstOrNull()?.let { onOpenNight(it.id) } }
            ) {
                Column(horizontalAlignment = Alignment.End) {
                    Text(hoursAndMinutes(day.duration), color = SleepGuardTheme.palette.textPrimary, fontSize = 14.sp)
                    Text(
                        stringResource(R.string.statistics_snoring_total, hoursAndMinutes(day.snoringMinutes.minutes)),
                        color = SleepGuardTheme.palette.snoringColor(day.loudestIntensity),
                        fontSize = 12.sp
                    )
                }
            }
        }
    }
}

/** "NOV 7 – NOV 13", the average score, and the trend against the week before. */
@Composable
private fun Header(stats: NightDayStats, trend: ScoreTrend?) {
    val palette = SleepGuardTheme.palette
    val date = rememberDateFormat(Skeleton.MONTH_DAY)
    val locale = currentLocale()
    Column(Modifier.semantics(mergeDescendants = true) {}, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        val first = stats.days.firstOrNull()
        val last = stats.days.lastOrNull()
        if (first != null && last != null) {
            SmallCaps("${date.format(first.date)} – ${date.format(last.date)}".uppercase(locale))
        }
        Row(
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(Spacing.m - Spacing.xs)
        ) {
            Text("${stats.averageScore}", color = palette.textPrimary, fontSize = 52.sp, fontWeight = FontWeight.Bold)
            Column(Modifier.padding(bottom = Spacing.s), verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                Text(
                    stringResource(R.string.statistics_avg_sleep_score),
                    color = palette.textSecondary,
                    fontSize = 13.sp
                )
                if (trend != null) {
                    val arrow = if (trend.isPositive) "↗" else "↘"
                    Text(
                        "$arrow ${stringResource(R.string.statistics_trend_vs_previous_week, trend.diff)}",
                        color = if (trend.isPositive) palette.scoreGreen else palette.scoreRed,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}

/** "SNORING · MIN": a bar per day, scaled to the highest, and the legend. */
@Composable
private fun SnoringDays(stats: NightDayStats) {
    val palette = SleepGuardTheme.palette
    val narrow = rememberDateFormat(Skeleton.WEEKDAY_NARROW)
    val long = rememberDateFormat(Skeleton.WEEKDAY_LONG)
    Column(
        Modifier.background(palette.bgCard.copy(alpha = 0.4f), Radii.card).padding(Spacing.m),
        verticalArrangement = Arrangement.spacedBy(Spacing.m - Spacing.xs)
    ) {
        SmallCaps(stringResource(R.string.statistics_snoring_minutes))
        BarChart(
            bars = stats.days.map { day ->
                Bar(
                    label = narrow.format(day.date),
                    value = day.snoringMinutes,
                    color = palette.snoringColor(day.loudestIntensity),
                    description = long.format(day.date),
                    valueDescription = hoursAndMinutes(day.snoringMinutes.minutes)
                )
            },
            maxBarHeight = 80.dp,
            minBarHeight = 4.dp,
            spacing = Spacing.xs
        )
        Legend(snoringLegend())
    }
}
