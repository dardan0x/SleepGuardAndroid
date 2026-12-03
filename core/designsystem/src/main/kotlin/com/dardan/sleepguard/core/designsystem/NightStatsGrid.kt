package com.dardan.sleepguard.core.designsystem

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import java.text.NumberFormat
import kotlin.time.Duration

/** A night's four stats, two by two: duration, snoring share, snore time, events. */
@Composable
public fun NightStatsGrid(
    duration: Duration,
    snoringShare: Double,
    snoringDuration: Duration,
    eventCount: Int,
    modifier: Modifier = Modifier
) {
    val palette = SleepGuardTheme.palette
    val locale = LocalConfiguration.current.locales[0]
    val percent = remember(locale) { NumberFormat.getPercentInstance(locale) }
    Column(modifier, verticalArrangement = Arrangement.spacedBy(Spacing.s)) {
        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.s)) {
            StatCard(
                stringResource(R.string.designsystem_stat_duration),
                clock(duration),
                palette.accent,
                Modifier.weight(1f)
            )
            StatCard(
                stringResource(R.string.designsystem_stat_snoring),
                percent.format(snoringShare),
                palette.scoreAmber,
                Modifier.weight(1f)
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.s)) {
            StatCard(
                stringResource(R.string.designsystem_stat_snore_time),
                clock(snoringDuration),
                palette.scoreRed,
                Modifier.weight(1f)
            )
            StatCard(
                stringResource(R.string.designsystem_stat_events),
                "$eventCount",
                palette.scoreAmber,
                Modifier.weight(1f)
            )
        }
    }
}
