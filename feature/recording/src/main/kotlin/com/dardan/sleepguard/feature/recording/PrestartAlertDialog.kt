package com.dardan.sleepguard.feature.recording

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource

/** The microphone isn't allowed (open Settings), or the phone isn't charging (start anyway). */
@Composable
internal fun PrestartAlertDialog(alert: PrestartAlert, appName: String, actions: PrestartActions) {
    val cancel = @Composable {
        TextButton(onClick = actions.onAlertDismissed) { Text(stringResource(R.string.recording_action_cancel)) }
    }
    when (alert) {
        PrestartAlert.MICROPHONE -> AlertDialog(
            onDismissRequest = actions.onAlertDismissed,
            title = { Text(stringResource(R.string.recording_microphone_alert_title)) },
            text = { Text(stringResource(R.string.recording_microphone_alert_message, appName)) },
            confirmButton = {
                TextButton(onClick = {
                    actions.onAlertDismissed()
                    actions.onOpenSettings()
                }) { Text(stringResource(R.string.recording_microphone_alert_open_settings)) }
            },
            dismissButton = cancel
        )

        PrestartAlert.CHARGING -> AlertDialog(
            onDismissRequest = actions.onAlertDismissed,
            title = { Text(stringResource(R.string.recording_charging_alert_title)) },
            text = { Text(stringResource(R.string.recording_charging_alert_message)) },
            confirmButton = {
                TextButton(onClick = actions.onStartAnyway) {
                    Text(stringResource(R.string.recording_charging_alert_start_anyway))
                }
            },
            dismissButton = cancel
        )
    }
}
