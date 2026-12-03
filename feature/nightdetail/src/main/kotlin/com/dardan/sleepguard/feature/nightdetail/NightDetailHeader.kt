package com.dardan.sleepguard.feature.nightdetail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.dardan.sleepguard.core.designsystem.ScoreGauge
import com.dardan.sleepguard.core.designsystem.SleepGuardTheme
import com.dardan.sleepguard.core.designsystem.Spacing
import com.dardan.sleepguard.core.designsystem.StatCard
import com.dardan.sleepguard.core.designsystem.clock
import java.text.NumberFormat

/** Score ring and four stats (duration, snoring share, snore time, events), and disturbances when there are any. */
@Composable
internal fun NightDetailHeader(state: NightDetailUiState.Loaded) {
    val palette = SleepGuardTheme.palette
    val percent = remember { NumberFormat.getPercentInstance() }
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.m)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.m)) {
            ScoreGauge(score = state.summary.score)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(Spacing.s)) {
                Row(horizontalArrangement = Arrangement.spacedBy(Spacing.s)) {
                    StatCard(
                        stringResource(R.string.nightdetail_stat_duration),
                        clock(state.duration),
                        palette.accent,
                        Modifier.weight(1f)
                    )
                    StatCard(
                        stringResource(R.string.nightdetail_stat_snoring),
                        percent.format(state.summary.snoringShare),
                        palette.scoreAmber,
                        Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(Spacing.s)) {
                    StatCard(
                        stringResource(R.string.nightdetail_stat_snore_time),
                        clock(state.summary.snoringDuration),
                        palette.scoreRed,
                        Modifier.weight(1f)
                    )
                    StatCard(
                        stringResource(R.string.nightdetail_stat_events),
                        "${state.summary.eventCount}",
                        palette.scoreAmber,
                        Modifier.weight(1f)
                    )
                }
            }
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
