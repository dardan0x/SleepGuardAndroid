package com.dardan.sleepguard.feature.history

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.dardan.sleepguard.core.designsystem.SleepGuardTheme

/** The alert that is due: confirm a delete, or say it failed. */
@Composable
internal fun HistoryAlertDialog(alert: HistoryAlert, actions: HistoryActions) {
    when (alert) {
        is HistoryAlert.ConfirmDelete -> AlertDialog(
            onDismissRequest = actions.onAlertDismissed,
            title = { Text(stringResource(R.string.history_delete_confirm_title)) },
            text = { Text(stringResource(R.string.history_delete_confirm_message)) },
            confirmButton = {
                TextButton(onClick = { actions.onDeleteConfirmed(alert.night) }) {
                    Text(stringResource(R.string.history_action_delete), color = SleepGuardTheme.palette.destructive)
                }
            },
            dismissButton = {
                TextButton(onClick = actions.onAlertDismissed) { Text(stringResource(R.string.history_action_cancel)) }
            }
        )

        HistoryAlert.DeleteFailed -> AlertDialog(
            onDismissRequest = actions.onAlertDismissed,
            title = { Text(stringResource(R.string.history_delete_failed_title)) },
            text = { Text(stringResource(R.string.history_delete_failed_message)) },
            confirmButton = {
                TextButton(onClick = actions.onAlertDismissed) { Text(stringResource(R.string.history_action_ok)) }
            }
        )
    }
}
