package com.dardan.sleepguard.feature.statistics

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.dardan.sleepguard.core.designsystem.MessageAction
import com.dardan.sleepguard.core.designsystem.MessageState
import com.dardan.sleepguard.core.designsystem.SleepGuardTheme
import com.dardan.sleepguard.core.designsystem.Spacing
import com.dardan.sleepguard.core.designsystem.StartRecordingButton

/** Where the dashboard leads. The app maps each to navigation. */
internal class StatisticsActions(
    val onShowTrends: () -> Unit,
    val onShowCalendar: () -> Unit,
    val onShowLastSevenNights: () -> Unit,
    val onStartRecording: () -> Unit,
    val onOpenProfile: () -> Unit,
    val onProfilePromptDismissed: () -> Unit
)

/**
 * The Statistics tab: its title with Calendar, then the profile prompt when due and the
 * dashboard with Start Recording pinned below it, or its loading and empty states. The empty
 * state starts the first recording.
 */
@Composable
internal fun StatisticsScreen(state: StatisticsUiState, actions: StatisticsActions) {
    Column(Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.padding(start = Spacing.m, end = Spacing.s, top = Spacing.s),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                stringResource(R.string.statistics_title),
                color = SleepGuardTheme.palette.textPrimary,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f).semantics { heading() }
            )
            TextButton(onClick = actions.onShowCalendar) { Text(stringResource(R.string.statistics_calendar_button)) }
        }
        when (state) {
            StatisticsUiState.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }

            StatisticsUiState.Empty -> MessageState(
                title = stringResource(R.string.statistics_empty_title),
                message = stringResource(R.string.statistics_empty_message),
                action = MessageAction(stringResource(R.string.statistics_start_recording), actions.onStartRecording)
            )

            is StatisticsUiState.Loaded -> {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = Spacing.l, vertical = Spacing.s + Spacing.xs / 2),
                    verticalArrangement = Arrangement.spacedBy(Spacing.m)
                ) {
                    if (state.showsProfilePrompt) {
                        ProfilePromptCard(actions.onOpenProfile, actions.onProfilePromptDismissed)
                    }
                    DashboardContent(state, actions)
                }
                Box(Modifier.padding(start = Spacing.l, end = Spacing.l, bottom = Spacing.s)) {
                    StartRecordingButton(stringResource(R.string.statistics_start_recording), actions.onStartRecording)
                }
            }
        }
    }
}
