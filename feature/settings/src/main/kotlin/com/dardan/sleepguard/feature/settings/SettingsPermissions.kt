package com.dardan.sleepguard.feature.settings

import androidx.compose.foundation.clickable
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.sp
import com.dardan.sleepguard.core.designsystem.SleepGuardTheme

/**
 * The microphone and background battery use. Either one not given: a tap opens the system's
 * screen where it can be (the app's settings, the battery-optimisation list).
 */
@Composable
internal fun PermissionsSection(access: SettingsAccess?, actions: SettingsActions) {
    if (access == null) return
    SettingsCard(stringResource(R.string.settings_section_permissions)) {
        AccessRow(
            stringResource(R.string.settings_microphone_access),
            access.microphone,
            R.string.settings_microphone_allowed,
            R.string.settings_microphone_not_allowed,
            actions.onOpenSystemSettings
        )
        HorizontalDivider(color = SleepGuardTheme.palette.border)
        AccessRow(
            stringResource(R.string.settings_battery),
            access.batteryUnrestricted,
            R.string.settings_battery_unrestricted,
            R.string.settings_battery_restricted,
            actions.onOpenBatterySettings
        )
    }
}

@Composable
private fun AccessRow(title: String, given: Boolean, givenText: Int, notGivenText: Int, onOpen: () -> Unit) {
    val palette = SleepGuardTheme.palette
    val modifier = if (given) Modifier else Modifier.clickable(role = Role.Button, onClick = onOpen)
    SettingsRow(title, modifier) {
        Text(
            stringResource(if (given) givenText else notGivenText),
            color = if (given) palette.scoreGreen else palette.destructive,
            fontSize = 16.sp
        )
    }
}
