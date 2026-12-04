package com.dardan.sleepguard.feature.settings

import android.Manifest
import android.content.pm.PackageManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle

/**
 * Settings, connected to its ViewModel. The microphone permission is checked each time the
 * screen resumes (the user may have changed it in the system's settings). [version] is the
 * app's; [onOpenSystemSettings] goes out to the app, which opens the app's system settings.
 */
@Composable
public fun SettingsRoute(viewModel: SettingsViewModel, version: String, onOpenSystemSettings: () -> Unit) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    LifecycleResumeEffect(context) {
        viewModel.onMicrophoneChecked(
            context.checkSelfPermission(Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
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
            onDeleteAllRequested = viewModel::onDeleteAllRequested,
            onDeleteAllConfirmed = viewModel::onDeleteAllConfirmed,
            onAlertDismissed = viewModel::onAlertDismissed
        )
    )
}
