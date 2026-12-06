package com.dardan.sleepguard.feature.nightdetail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.dardan.sleepguard.core.designsystem.NightStatsGrid
import com.dardan.sleepguard.core.designsystem.ScoreGauge
import com.dardan.sleepguard.core.designsystem.SleepGuardTheme
import com.dardan.sleepguard.core.designsystem.Spacing
import com.dardan.sleepguard.core.designsystem.StatCard

/**
 * Score ring and four stats (duration, snoring share, snore time, events), and disturbances when there
 * are any. The stats sit beside the ring while they have room ([GRID_MIN_WIDTH] at the default text
 * size), and move under it on a narrow screen or with large text, rather than break their words.
 */
@Composable
internal fun NightDetailHeader(state: NightDetailUiState.Loaded) {
    val palette = SleepGuardTheme.palette
    val gridMinWidth = GRID_MIN_WIDTH * LocalDensity.current.fontScale
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.m)) {
        FlowRow(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(Spacing.m, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(Spacing.m),
            itemVerticalAlignment = Alignment.CenterVertically
        ) {
            ScoreGauge(score = state.summary.score)
            NightStatsGrid(
                duration = state.duration,
                snoringShare = state.summary.snoringShare,
                snoringDuration = state.summary.snoringDuration,
                eventCount = state.summary.eventCount,
                modifier = Modifier.weight(1f).widthIn(min = gridMinWidth)
            )
        }
        if (state.disturbances > 0) {
            StatCard(
                stringResource(R.string.nightdetail_stat_disturbances),
                "${state.disturbances}",
                palette.noise,
                Modifier.fillMaxWidth()
            )
        }
    }
}

/** The stats' narrowest at the default text size: two cards that hold "Snore Time" and "10:58:00". */
private val GRID_MIN_WIDTH = 220.dp
