package com.dardan.sleepguard.feature.settings

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.dardan.sleepguard.core.designsystem.SleepGuardTheme

/** The alert that is due: confirm deleting everything or old audio, or say something failed. */
@Composable
internal fun SettingsAlertDialog(alert: SettingsAlert, actions: SettingsActions) {
    when (alert) {
        SettingsAlert.ConfirmDeleteAll -> AlertDialog(
            onDismissRequest = actions.onAlertDismissed,
            title = { Text(stringResource(R.string.settings_delete_all_confirm_title)) },
            text = { Text(stringResource(R.string.settings_delete_all_confirm_message)) },
            confirmButton = {
                TextButton(onClick = actions.onAlertConfirmed) {
                    Text(
                        stringResource(R.string.settings_action_delete_all),
                        color = SleepGuardTheme.palette.destructive
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = actions.onAlertDismissed) { Text(stringResource(R.string.settings_action_cancel)) }
            }
        )

        is SettingsAlert.ConfirmStorageLimit -> ConfirmStricterLimit(alert.turningOn, actions)

        is SettingsAlert.ConfirmDayLimit -> ConfirmStricterLimit(alert.turningOn, actions)

        SettingsAlert.DeleteAllFailed -> Failure(
            stringResource(R.string.settings_delete_all_failed_title),
            stringResource(R.string.settings_delete_all_failed_message),
            actions.onAlertDismissed
        )

        SettingsAlert.SaveFailed -> Failure(
            stringResource(R.string.settings_save_failed_title),
            stringResource(R.string.settings_save_failed_message),
            actions.onAlertDismissed
        )

        SettingsAlert.HealthUnavailable -> Failure(
            stringResource(R.string.settings_health_unavailable_title),
            stringResource(R.string.settings_health_unavailable_message),
            actions.onAlertDismissed
        )
    }
}

/** Turning a limit on, or lowering it, deletes old audio: Delete or Cancel. */
@Composable
private fun ConfirmStricterLimit(turningOn: Boolean, actions: SettingsActions) {
    AlertDialog(
        onDismissRequest = actions.onAlertDismissed,
        title = { Text(stringResource(R.string.settings_lower_limit_title)) },
        text = {
            Text(
                stringResource(
                    if (turningOn) R.string.settings_limit_on_message else R.string.settings_lower_limit_message
                )
            )
        },
        confirmButton = {
            TextButton(onClick = actions.onAlertConfirmed) {
                Text(stringResource(R.string.settings_action_delete), color = SleepGuardTheme.palette.destructive)
            }
        },
        dismissButton = {
            TextButton(onClick = actions.onAlertDismissed) { Text(stringResource(R.string.settings_action_cancel)) }
        }
    )
}

@Composable
private fun Failure(title: String, message: String, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = { Text(message) },
        confirmButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.settings_action_ok)) } }
    )
}
