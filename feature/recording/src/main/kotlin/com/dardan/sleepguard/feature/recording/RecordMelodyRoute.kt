package com.dardan.sleepguard.feature.recording

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle

/**
 * The Record page, connected to its ViewModel: asks for the microphone when it opens (Record
 * stays off without it), names a take as it is kept, and closes ([onClosed]) on Back or once kept.
 */
@Composable
internal fun RecordMelodyRoute(viewModel: RecordMelodyViewModel, onClosed: () -> Unit) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val request = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        viewModel.onMicrophoneChecked(it)
    }
    LaunchedEffect(Unit) {
        val permission = Manifest.permission.RECORD_AUDIO
        if (context.checkSelfPermission(permission) == PackageManager.PERMISSION_GRANTED) {
            viewModel.onMicrophoneChecked(true)
        } else {
            request.launch(permission)
        }
    }
    val close = {
        viewModel.onClosed()
        onClosed()
    }
    LaunchedEffect(state.saved) { if (state.saved) close() }
    val name = stringResource(R.string.melody_custom_name, state.nameNumber)
    RecordMelodyScreen(
        state,
        RecordMelodyActions(
            onRecordToggle = viewModel::onRecordToggle,
            onPlayToggle = viewModel::onPlayToggle,
            onSave = { viewModel.onSave(name) },
            onReRecord = viewModel::onReRecord,
            onBack = close
        )
    )
}
