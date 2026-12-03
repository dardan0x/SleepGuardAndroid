package com.dardan.sleepguard.feature.statistics

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.dardan.sleepguard.core.designsystem.SleepGuardTheme
import com.dardan.sleepguard.core.designsystem.Spacing
import com.dardan.sleepguard.core.designsystem.StatCard
import com.dardan.sleepguard.core.designsystem.hoursAndMinutes
import com.dardan.sleepguard.core.domain.rules.NightDay
import com.dardan.sleepguard.core.domain.rules.NightDayStats
import kotlin.time.Duration.Companion.minutes

/** Average snoring, total events, and the best and worst days ("91 Tue"). */
@Composable
internal fun LastSevenNightsStats(stats: NightDayStats) {
    val palette = SleepGuardTheme.palette
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.s)) {
        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.s)) {
            StatCard(
                stringResource(R.string.statistics_avg_snoring),
                hoursAndMinutes(stats.averageSnoringMinutes.minutes),
                palette.scoreAmber,
                Modifier.weight(1f)
            )
            StatCard(
                stringResource(R.string.statistics_total_events),
                "${stats.eventCount}",
                palette.scoreAmber,
                Modifier.weight(1f)
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.s)) {
            StatCard(
                stringResource(R.string.statistics_best),
                scoreAndDay(stats.best),
                palette.scoreGreen,
                Modifier.weight(1f),
                valueColor = palette.scoreGreen
            )
            StatCard(
                stringResource(R.string.statistics_worst),
                scoreAndDay(stats.worst),
                palette.scoreRed,
                Modifier.weight(1f),
                valueColor = palette.scoreRed
            )
        }
    }
}

/** "91 Tue"; a dash without days. */
@Composable
private fun scoreAndDay(day: NightDay?): String {
    val weekday = rememberDateFormat(Skeleton.WEEKDAY_SHORT)
    return day?.let { stringResource(R.string.statistics_score_and_day, it.averageScore, weekday.format(it.date)) }
        ?: "—"
}
