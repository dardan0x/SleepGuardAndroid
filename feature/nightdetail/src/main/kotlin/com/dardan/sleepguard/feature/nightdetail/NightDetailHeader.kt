package com.dardan.sleepguard.feature.nightdetail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.dardan.sleepguard.core.designsystem.NightStatsGrid
import com.dardan.sleepguard.core.designsystem.ScoreGauge
import com.dardan.sleepguard.core.designsystem.SleepGuardTheme
import com.dardan.sleepguard.core.designsystem.Spacing
import com.dardan.sleepguard.core.designsystem.StatCard

/** Score ring and four stats (duration, snoring share, snore time, events), and disturbances when there are any. */
@Composable
internal fun NightDetailHeader(state: NightDetailUiState.Loaded) {
    val palette = SleepGuardTheme.palette
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.m)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.m)) {
            ScoreGauge(score = state.summary.score)
            NightStatsGrid(
                duration = state.duration,
                snoringShare = state.summary.snoringShare,
                snoringDuration = state.summary.snoringDuration,
                eventCount = state.summary.eventCount,
                modifier = Modifier.weight(1f)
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
