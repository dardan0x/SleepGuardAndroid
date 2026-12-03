package com.dardan.sleepguard.feature.recording

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle

/**
 * The prestart, connected to its ViewModel and the system's permission prompt: the
 * microphone, and the notification (Android 13+) the recording service shows. The
 * app starts the night ([onStartNight] with the delay), closes the screen ([onCancel])
 * and opens the app's settings ([onOpenSettings]).
 */
@Composable
public fun PrestartRoute(
    viewModel: PrestartViewModel,
    appName: String,
    onStartNight: (delayMinutes: Int) -> Unit,
    onCancel: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val permissions = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
        viewModel.onPermissionsResult(microphoneGranted = it[Manifest.permission.RECORD_AUDIO] == true)
    }
    LaunchedEffect(state.requestingPermissions) {
        if (state.requestingPermissions) permissions.launch(PERMISSIONS)
    }
    LaunchedEffect(state.startWithDelay) {
        state.startWithDelay?.let {
            viewModel.onNightStarted()
            onStartNight(it)
        }
    }
    PrestartScreen(
        state = state,
        appName = appName,
        actions = PrestartActions(
            onDelaySelected = viewModel::onDelaySelected,
            onStart = viewModel::onStart,
            onCancel = onCancel,
            onStartAnyway = viewModel::onStartAnyway,
            onOpenSettings = onOpenSettings,
            onAlertDismissed = viewModel::onAlertDismissed
        )
    )
}

private val PERMISSIONS: Array<String> = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
    arrayOf(Manifest.permission.RECORD_AUDIO, Manifest.permission.POST_NOTIFICATIONS)
} else {
    arrayOf(Manifest.permission.RECORD_AUDIO)
}
