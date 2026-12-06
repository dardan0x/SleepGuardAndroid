package com.dardan.sleepguard.feature.recording

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dardan.sleepguard.core.designsystem.Radii
import com.dardan.sleepguard.core.designsystem.ScoreGauge
import com.dardan.sleepguard.core.designsystem.SleepGuardTheme
import com.dardan.sleepguard.core.designsystem.Spacing
import com.dardan.sleepguard.core.designsystem.StatCard
import com.dardan.sleepguard.core.designsystem.hoursAndMinutes
import kotlin.math.roundToInt

/** The summary, connected to its ViewModel. Leaving it is the app's, once the night is done. */
@Composable
public fun SessionSummaryRoute(viewModel: SessionSummaryViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    SessionSummaryScreen(
        state,
        minimumMinutes = viewModel.minimumMinutes,
        onSave = viewModel::onSave,
        onDiscard = viewModel::onDiscard,
        onAlertDismissed = viewModel::onAlertDismissed
    )
}

/** How long, the score, snoring share and events, the interruptions banner, then Save or Discard. */
@Composable
internal fun SessionSummaryScreen(
    state: SessionSummaryUiState,
    minimumMinutes: Int,
    onSave: () -> Unit,
    onDiscard: () -> Unit,
    onAlertDismissed: () -> Unit
) {
    val palette = SleepGuardTheme.palette
    Column(
        Modifier.fillMaxSize().background(palette.bgPrimary).safeDrawingPadding().verticalScroll(rememberScrollState())
            .padding(Spacing.xl),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(32.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(Spacing.s)
        ) {
            Text(
                stringResource(R.string.recording_summary_title),
                color = palette.scoreGreen,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 2.sp
            )
            Text(
                stringResource(R.string.recording_summary_you_slept, hoursAndMinutes(state.night.duration)),
                color = palette.textPrimary,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.semantics { heading() }
            )
        }
        ScoreGauge(state.summary.score, size = 160.dp)
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            val percent = (state.summary.snoringShare * PERCENT).roundToInt()
            StatCard(
                stringResource(R.string.recording_summary_snoring),
                String.format(LocalConfiguration.current.locales[0], "%d%%", percent),
                palette.scoreAmber,
                Modifier.weight(1f)
            )
            StatCard(
                stringResource(R.string.recording_summary_events),
                state.summary.eventCount.toString(),
                palette.scoreAmber,
                Modifier.weight(1f)
            )
        }
        if (state.interruptions.isPositive()) {
            Text(
                stringResource(R.string.recording_summary_interruptions, hoursAndMinutes(state.interruptions)),
                color = palette.textSecondary,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.fillMaxWidth().background(palette.bgCard, Radii.small).padding(14.dp, 12.dp)
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Button(
                onClick = onSave,
                enabled = !state.busy,
                modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(containerColor = palette.bgCard)
            ) {
                Text(stringResource(R.string.recording_action_save), color = palette.textPrimary, fontSize = 17.sp)
            }
            TextButton(onClick = onDiscard, enabled = !state.busy) {
                Text(stringResource(R.string.recording_action_discard), color = palette.textSecondary, fontSize = 17.sp)
            }
        }
    }
    state.alert?.let { SummaryAlertDialog(it, minimumMinutes, onAlertDismissed) }
}

@Composable
private fun SummaryAlertDialog(alert: SummaryAlert, minimumMinutes: Int, onDismiss: () -> Unit) {
    val (title, message) = when (alert) {
        SummaryAlert.TOO_SHORT -> stringResource(R.string.recording_too_short_title) to
            pluralStringResource(R.plurals.recording_too_short_save_message, minimumMinutes, minimumMinutes)

        SummaryAlert.SAVE_FAILED -> stringResource(R.string.recording_save_failed_title) to
            stringResource(R.string.recording_save_failed_message)
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = { Text(message) },
        confirmButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.recording_action_ok)) } }
    )
}

private const val PERCENT = 100
