package com.dardan.sleepguard.feature.nightdetail

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dardan.sleepguard.core.domain.model.NightEventId

/**
 * The night detail, connected to its ViewModel. [onBack] and [onPlayEvent] (a row tapped: the
 * event the player starts on) go out to the app, which navigates.
 */
@Composable
public fun NightDetailRoute(viewModel: NightDetailViewModel, onBack: () -> Unit, onPlayEvent: (NightEventId) -> Unit) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    NightDetailScreen(
        state = state,
        onBack = onBack,
        onRetry = viewModel::retry,
        onFilterSelected = viewModel::onFilterSelected,
        onPlayEvent = onPlayEvent
    )
}
