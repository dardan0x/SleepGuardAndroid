package com.dardan.sleepguard.feature.nightdetail

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle

/** The night detail, connected to its ViewModel. [onBack] goes out to the app, which navigates. */
@Composable
public fun NightDetailRoute(viewModel: NightDetailViewModel, onBack: () -> Unit) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    NightDetailScreen(
        state = state,
        onBack = onBack,
        onRetry = viewModel::retry,
        onFilterSelected = viewModel::onFilterSelected
    )
}
