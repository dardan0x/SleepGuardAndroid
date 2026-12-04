package com.dardan.sleepguard.feature.settings

import android.Manifest
import android.content.pm.PackageManager
import android.os.PowerManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle

/**
 * Settings, connected to its ViewModel. The microphone permission and background battery use
 * are checked each time the screen resumes (the user may have changed them in the system's
 * settings). [version] is the app's; [onOpenSystemSettings] and [onOpenBatterySettings] go out
 * to the app, which opens the app's system settings or the battery-optimisation list.
 */
@Composable
public fun SettingsRoute(
    viewModel: SettingsViewModel,
    version: String,
    onOpenSystemSettings: () -> Unit,
    onOpenBatterySettings: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    LifecycleResumeEffect(context) {
        viewModel.onAccessChecked(
            SettingsAccess(
                microphone = context.checkSelfPermission(Manifest.permission.RECORD_AUDIO) ==
                    PackageManager.PERMISSION_GRANTED,
                batteryUnrestricted = context.getSystemService(PowerManager::class.java)
                    .isIgnoringBatteryOptimizations(context.packageName)
            )
        )
        onPauseOrDispose {}
    }
    SettingsScreen(
        state = state,
        version = version,
        actions = SettingsActions(
            onSensitivitySelected = viewModel::onSensitivitySelected,
            onSleepTalkingChanged = viewModel::onSleepTalkingChanged,
            onLimitStorageChanged = viewModel::onLimitStorageChanged,
            onStorageLimitSelected = viewModel::onStorageLimitSelected,
            onLimitDaysChanged = viewModel::onLimitDaysChanged,
            onMaxDaysSelected = viewModel::onMaxDaysSelected,
            onOpenSystemSettings = onOpenSystemSettings,
            onOpenBatterySettings = onOpenBatterySettings,
            onDeleteAllRequested = viewModel::onDeleteAllRequested,
            onAlertConfirmed = viewModel::onAlertConfirmed,
            onAlertDismissed = viewModel::onAlertDismissed
        )
    )
}
