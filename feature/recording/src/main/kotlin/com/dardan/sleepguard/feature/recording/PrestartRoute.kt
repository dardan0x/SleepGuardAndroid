package com.dardan.sleepguard.feature.recording

import android.Manifest
import android.os.PowerManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle

/**
 * The prestart, connected to its ViewModel and the system's permission prompt for
 * [permissions] (the app's: the microphone, and the notification where it is one). Whether
 * the system may stop the app in the background is checked on each resume. Where the brand has
 * the Snore Interrupter, [recordMelody] runs its Record page. The app starts
 * the night ([onStartNight] with the delay), closes the screen ([onCancel]) and opens the
 * app's settings ([onOpenSettings]) or the battery settings ([onOpenBatterySettings]).
 */
@Composable
public fun PrestartRoute(
    viewModel: PrestartViewModel,
    recordMelody: RecordMelodyViewModel?,
    appName: String,
    permissions: List<String>,
    onStartNight: (delayMinutes: Int) -> Unit,
    onCancel: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenBatterySettings: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    LifecycleResumeEffect(context) {
        val power = context.getSystemService(PowerManager::class.java)
        viewModel.onBatteryChecked(unrestricted = power.isIgnoringBatteryOptimizations(context.packageName))
        onPauseOrDispose {}
    }
    val request = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
        viewModel.onPermissionsResult(microphoneGranted = it[Manifest.permission.RECORD_AUDIO] == true)
    }
    LaunchedEffect(state.requestingPermissions) {
        if (state.requestingPermissions) request.launch(permissions.toTypedArray())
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
            onOpenBatterySettings = onOpenBatterySettings,
            onAlertDismissed = viewModel::onAlertDismissed,
            interrupter = InterrupterActions(
                onOpen = viewModel::onInterrupterOpened,
                onModeSelected = viewModel::onInterrupterModeSelected,
                onSound = viewModel::onSoundOpened,
                onMelodySelected = viewModel::onMelodySelected,
                onSoundDone = viewModel::onSoundDone,
                onSave = viewModel::onInterrupterSaved,
                onCancel = viewModel::onInterrupterCancelled,
                onRecord = viewModel::onRecordOpened,
                onDelete = viewModel::onMelodyDeleted,
                recordPage = { recordMelody?.let { RecordMelodyRoute(it, onClosed = viewModel::onRecordClosed) } }
            )
        )
    )
}
