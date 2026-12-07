package com.dardan.sleepguard.feature.settings

import android.Manifest
import android.content.pm.PackageManager
import android.os.PowerManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContract
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle

/**
 * Settings, connected to its ViewModel. The microphone permission and background battery use
 * are checked each time the screen resumes (the user may have changed them in the system's
 * settings). [version] is the app's; [onOpenSystemSettings] and [onOpenBatterySettings] go out
 * to the app, which opens the app's system settings or the battery-optimisation list;
 * [onOpenProfile] opens the profile editor.
 * [healthAccess] is Health Connect's screen asking for access (`null` in an app without it).
 * [onOpenDebugConfig] opens Debug Config, in debug builds; `null` (release) shows no row for it.
 */
@Composable
public fun SettingsRoute(
    viewModel: SettingsViewModel,
    version: String,
    healthAccess: ActivityResultContract<Unit, Boolean>?,
    onOpenSystemSettings: () -> Unit,
    onOpenBatterySettings: () -> Unit,
    onOpenProfile: () -> Unit,
    onOpenDebugConfig: (() -> Unit)? = null
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val requestHealth = healthAccess?.let { rememberLauncherForActivityResult(it, viewModel::onHealthAccessResult) }
    LaunchedEffect(state.askingHealth) {
        if (state.askingHealth != null) requestHealth?.launch(Unit)
    }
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
            onHealthSettingChanged = viewModel::onHealthSettingChanged,
            onOpenSystemSettings = onOpenSystemSettings,
            onOpenBatterySettings = onOpenBatterySettings,
            onOpenProfile = onOpenProfile,
            onBriefingChanged = viewModel::onBriefingChanged,
            onDeleteAllRequested = viewModel::onDeleteAllRequested,
            onAlertConfirmed = viewModel::onAlertConfirmed,
            onAlertDismissed = viewModel::onAlertDismissed,
            onOpenDebugConfig = onOpenDebugConfig
        )
    )
}
