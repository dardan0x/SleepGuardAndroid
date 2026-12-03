package com.dardan.sleepguard.feature.statistics

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.dardan.sleepguard.core.designsystem.Bar
import com.dardan.sleepguard.core.designsystem.BarChart
import com.dardan.sleepguard.core.designsystem.Legend
import com.dardan.sleepguard.core.designsystem.PillPicker
import com.dardan.sleepguard.core.designsystem.SleepGuardTheme
import com.dardan.sleepguard.core.designsystem.Spacing
import com.dardan.sleepguard.core.designsystem.StatCard
import com.dardan.sleepguard.core.designsystem.hoursAndMinutes
import kotlin.time.Duration.Companion.minutes

/** Trends: week or month, average snoring, a bar per day, and four stats. */
@Composable
internal fun TrendsScreen(state: TrendsUiState, onRangeSelected: (TrendsRange) -> Unit, onBack: () -> Unit) {
    PushedScreen(stringResource(R.string.statistics_trends_title), onBack, loading = state !is TrendsUiState.Loaded) {
        if (state !is TrendsUiState.Loaded) return@PushedScreen
        val palette = SleepGuardTheme.palette
        val period = state.period
        PillPicker(
            options = listOf(stringResource(R.string.statistics_week), stringResource(R.string.statistics_month)),
            selected = state.range.ordinal,
            onSelect = { onRangeSelected(TrendsRange.entries[it]) }
        )
        BigNumber(
            label = stringResource(R.string.statistics_avg_snoring),
            value = hoursAndMinutes(period.averageSnoringMinutes.minutes),
            unit = stringResource(R.string.statistics_avg_per_night)
        )
        val label = rememberDateFormat(if (state.range == TrendsRange.WEEK) Skeleton.WEEKDAY_SHORT else Skeleton.DAY)
        val spoken = rememberDateFormat(Skeleton.WEEKDAY_MONTH_DAY)
        BarChart(
            bars = state.bars.map { day ->
                Bar(
                    label = label.format(day.date),
                    value = day.snoringMinutes,
                    color = palette.snoringColor(day.loudestIntensity),
                    description = spoken.format(day.date),
                    valueDescription = hoursAndMinutes(day.snoringMinutes.minutes)
                )
            },
            maxBarHeight = 100.dp,
            minBarHeight = 4.dp,
            spacing = Spacing.xs
        )
        Legend(snoringLegend())
        Column(verticalArrangement = Arrangement.spacedBy(Spacing.m - Spacing.xs)) {
            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.m - Spacing.xs)) {
                StatCard(
                    stringResource(R.string.statistics_avg_score),
                    "${period.averageScore}",
                    palette.accent,
                    Modifier.weight(1f)
                )
                StatCard(
                    stringResource(R.string.statistics_best_night),
                    "${period.bestScore}",
                    palette.scoreGreen,
                    Modifier.weight(1f)
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.m - Spacing.xs)) {
                StatCard(
                    stringResource(R.string.statistics_worst_night),
                    "${period.worstScore}",
                    palette.snoreLoud,
                    Modifier.weight(1f)
                )
                StatCard(
                    stringResource(R.string.statistics_total_events),
                    "${period.eventCount}",
                    palette.textTertiary,
                    Modifier.weight(1f)
                )
            }
        }
    }
}
