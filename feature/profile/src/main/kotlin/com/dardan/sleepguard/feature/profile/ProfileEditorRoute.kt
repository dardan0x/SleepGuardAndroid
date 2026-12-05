package com.dardan.sleepguard.feature.profile

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle

/** The profile editor, connected to its ViewModel. [onClose] goes out to the app once the editor is done. */
@Composable
public fun ProfileEditorRoute(viewModel: ProfileEditorViewModel, onClose: () -> Unit) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(state.closed) {
        if (state.closed) onClose()
    }
    ProfileEditorScreen(
        state,
        ProfileEditorActions(
            onChanged = viewModel::onChanged,
            onTextChanged = viewModel::onTextChanged,
            onNext = viewModel::onNext,
            onBack = viewModel::onBack,
            onSave = viewModel::onSave,
            onClose = viewModel::onClose,
            onAlertDismissed = viewModel::onAlertDismissed
        )
    )
}
