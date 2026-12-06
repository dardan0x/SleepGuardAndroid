package com.dardan.sleepguard.feature.nightdetail

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.dardan.sleepguard.core.designsystem.SleepGuardTheme

/** Export PDF report, in the top bar; while the report is made, a spinner in its place. */
@Composable
internal fun ReportButton(isMaking: Boolean, onExport: () -> Unit) {
    if (isMaking) {
        val label = stringResource(R.string.nightdetail_making_report)
        Box(Modifier.size(48.dp).semantics { contentDescription = label }, contentAlignment = Alignment.Center) {
            CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
        }
    } else {
        IconButton(onClick = onExport) {
            Icon(
                painterResource(R.drawable.ic_nightdetail_report),
                contentDescription = stringResource(R.string.nightdetail_export_report),
                tint = SleepGuardTheme.palette.accent
            )
        }
    }
}

@Composable
internal fun NightDetailAlertDialog(alert: NightDetailAlert, onDismiss: () -> Unit) {
    when (alert) {
        NightDetailAlert.REPORT_FAILED -> AlertDialog(
            onDismissRequest = onDismiss,
            title = { Text(stringResource(R.string.nightdetail_report_failed_title)) },
            text = { Text(stringResource(R.string.nightdetail_report_failed_message)) },
            confirmButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.nightdetail_ok)) } }
        )
    }
}
