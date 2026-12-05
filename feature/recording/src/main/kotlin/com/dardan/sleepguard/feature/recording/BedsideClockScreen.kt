package com.dardan.sleepguard.feature.recording

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dardan.sleepguard.core.designsystem.SleepGuardTheme
import com.dardan.sleepguard.core.designsystem.Spacing
import com.dardan.sleepguard.core.designsystem.StopRecordingButton
import java.time.ZoneId

/** The bedside clock, connected to its ViewModel. The screen stays on while it shows, as on iOS. */
@Composable
public fun BedsideClockRoute(viewModel: BedsideClockViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val view = LocalView.current
    DisposableEffect(view) {
        view.keepScreenOn = true
        onDispose { view.keepScreenOn = false }
    }
    BedsideClockScreen(
        state = state,
        actions = BedsideActions(
            onStop = viewModel::onStop,
            onKeepRecording = viewModel::onKeepRecording,
            onStopAnyway = viewModel::onStopAnyway,
            onFailureAcknowledged = viewModel::onFailureAcknowledged,
            onStopMelody = viewModel::onStopMelody,
            onMuteMelody = viewModel::onMuteMelody
        ),
        minimumMinutes = viewModel.minimumMinutes
    )
}

internal class BedsideActions(
    val onStop: () -> Unit,
    val onKeepRecording: () -> Unit,
    val onStopAnyway: () -> Unit,
    val onFailureAcknowledged: () -> Unit,
    val onStopMelody: () -> Unit,
    val onMuteMelody: () -> Unit
)

/**
 * The screen left on the nightstand: events so far, the Snore Interrupter's banner or controls, a
 * dim clock, how long it has recorded, the snoring tier, Stop.
 */
@Composable
internal fun BedsideClockScreen(
    state: BedsideUiState,
    actions: BedsideActions,
    minimumMinutes: Int,
    zone: ZoneId = ZoneId.systemDefault()
) {
    Column(
        Modifier.fillMaxSize().background(SleepGuardTheme.palette.bgPrimary).safeDrawingPadding(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(Modifier.fillMaxWidth().padding(top = Spacing.m, start = Spacing.xl, end = Spacing.xl)) {
            Spacer(Modifier.weight(1f))
            EventsBadge(state.eventCount)
        }
        state.interrupter?.let { MelodyControls(it, actions) }
        Spacer(Modifier.weight(1f))
        ClockFace(state.time, zone)
        Spacer(Modifier.weight(1f))
        RecordingStatus(state.elapsed, state.db, state.time)
        Spacer(Modifier.weight(1f))
        SnoreStatus(state.snoreState)
        Spacer(Modifier.weight(1f))
        Column(Modifier.padding(start = Spacing.xl, end = Spacing.xl, bottom = 32.dp)) {
            StopRecordingButton(stringResource(R.string.recording_action_stop), state.canStop, actions.onStop)
        }
    }
    state.alert?.let { BedsideAlertDialog(it, actions, minimumMinutes) }
}

@Composable
private fun BedsideAlertDialog(alert: BedsideAlert, actions: BedsideActions, minimumMinutes: Int) {
    when (alert) {
        BedsideAlert.EARLY_STOP -> AlertDialog(
            onDismissRequest = actions.onKeepRecording,
            title = { Text(stringResource(R.string.recording_too_short_title)) },
            text = {
                Text(pluralStringResource(R.plurals.recording_too_short_stop_message, minimumMinutes, minimumMinutes))
            },
            confirmButton = {
                TextButton(onClick = actions.onStopAnyway) {
                    Text(
                        stringResource(R.string.recording_action_stop_anyway),
                        color = SleepGuardTheme.palette.destructive
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = actions.onKeepRecording) {
                    Text(stringResource(R.string.recording_action_keep_recording))
                }
            }
        )

        BedsideAlert.START_FAILED -> AlertDialog(
            onDismissRequest = actions.onFailureAcknowledged,
            title = { Text(stringResource(R.string.recording_start_failed_title)) },
            text = { Text(stringResource(R.string.recording_start_failed_message)) },
            confirmButton = {
                TextButton(onClick = actions.onFailureAcknowledged) {
                    Text(stringResource(R.string.recording_action_ok))
                }
            }
        )
    }
}
