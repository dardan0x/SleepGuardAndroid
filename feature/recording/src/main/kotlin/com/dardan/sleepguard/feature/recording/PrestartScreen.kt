package com.dardan.sleepguard.feature.recording

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dardan.sleepguard.core.designsystem.Radii
import com.dardan.sleepguard.core.designsystem.SleepGuardTheme
import com.dardan.sleepguard.core.designsystem.Spacing
import com.dardan.sleepguard.core.designsystem.StartRecordingButton

/** What the prestart asks for. The app maps [onCancel] and [onOpenSettings]; the rest go to the ViewModel. */
internal class PrestartActions(
    val onDelaySelected: (Int) -> Unit,
    val onStart: () -> Unit,
    val onCancel: () -> Unit,
    val onStartAnyway: () -> Unit,
    val onOpenSettings: () -> Unit,
    val onOpenBatterySettings: () -> Unit,
    val onAlertDismissed: () -> Unit,
    val interrupter: InterrupterActions
)

/**
 * Before a night: what to expect, the tips, the start delay, the Snore Interrupter where the brand
 * has it, then Start and Cancel at the bottom.
 */
@Composable
internal fun PrestartScreen(state: PrestartUiState, appName: String, actions: PrestartActions) {
    val palette = SleepGuardTheme.palette
    Column(Modifier.fillMaxSize().background(palette.bgPrimary)) {
        Column(
            Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = Spacing.xl),
            verticalArrangement = Arrangement.spacedBy(Spacing.xl)
        ) {
            PrestartHeader()
            PrestartTips(state.batteryRestricted, actions.onOpenBatterySettings)
            DelayOptions(state.delayMinutes, actions.onDelaySelected)
            state.interrupter?.let { InterrupterRow(it.mode, actions.interrupter.onOpen) }
        }
        Column(
            Modifier.padding(horizontal = Spacing.xl).navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            StartRecordingButton(stringResource(R.string.recording_action_start), onClick = actions.onStart)
            TextButton(onClick = actions.onCancel) {
                Text(
                    stringResource(R.string.recording_action_cancel),
                    color = palette.textSecondary,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
    state.alert?.let { PrestartAlertDialog(it, appName, actions) }
    state.interrupter?.let { now -> now.editing?.let { InterrupterSheet(it, now.recordings, actions.interrupter) } }
}

/** Moon tile, title and body copy. */
@Composable
private fun PrestartHeader() {
    val palette = SleepGuardTheme.palette
    Column(
        Modifier.fillMaxWidth().padding(top = Spacing.xl),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Spacing.s)
    ) {
        Box(Modifier.size(100.dp).background(palette.bgCard, RoundedCornerShape(24.dp)), Alignment.Center) {
            Text(MOON, fontSize = 44.sp, color = palette.accent)
        }
        Text(
            stringResource(R.string.recording_prestart_title),
            color = palette.textPrimary,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            modifier = Modifier.semantics { heading() }
        )
        Text(
            stringResource(R.string.recording_prestart_body),
            color = palette.textSecondary,
            fontSize = 16.sp,
            textAlign = TextAlign.Center
        )
    }
}

/** Keep the phone close, stay plugged in; while the system may stop the app, a tip that opens its battery settings. */
@Composable
private fun PrestartTips(batteryRestricted: Boolean, onOpenBatterySettings: () -> Unit) {
    val palette = SleepGuardTheme.palette
    Column(Modifier.fillMaxWidth().background(palette.bgCard, Radii.card)) {
        TipRow(stringResource(R.string.recording_prestart_tip_phone))
        HorizontalDivider(Modifier.padding(start = 52.dp), color = palette.border)
        TipRow(stringResource(R.string.recording_prestart_tip_plugged_in))
        if (batteryRestricted) {
            HorizontalDivider(Modifier.padding(start = 52.dp), color = palette.border)
            TipRow(
                stringResource(R.string.recording_prestart_tip_battery),
                Modifier.clickable(role = Role.Button, onClick = onOpenBatterySettings),
                palette.accent
            )
        }
    }
}

@Composable
private fun TipRow(text: String, modifier: Modifier = Modifier, color: Color = SleepGuardTheme.palette.textSecondary) {
    val palette = SleepGuardTheme.palette
    Row(
        modifier.fillMaxWidth().heightIn(min = 48.dp).padding(horizontal = Spacing.m, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(8.dp).background(palette.accent, RoundedCornerShape(4.dp)))
        Text(text, color = color, fontSize = 16.sp, modifier = Modifier.padding(start = 28.dp))
    }
}

private const val MOON = "☾"
