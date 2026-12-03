package com.dardan.sleepguard.feature.history

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dardan.sleepguard.core.domain.model.NightId

/** History, connected to its ViewModel. [onOpenNight] goes out to the app, which navigates. */
@Composable
public fun HistoryRoute(viewModel: HistoryViewModel, onOpenNight: (NightId) -> Unit) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    HistoryScreen(
        state = state,
        actions = HistoryActions(
            onOpenNight = onOpenNight,
            onDeleteRequested = viewModel::onDeleteRequested,
            onDeleteConfirmed = viewModel::onDeleteConfirmed,
            onAlertDismissed = viewModel::onAlertDismissed
        )
    )
}
