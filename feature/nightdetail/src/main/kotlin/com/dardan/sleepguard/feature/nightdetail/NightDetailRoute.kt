package com.dardan.sleepguard.feature.nightdetail

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dardan.sleepguard.core.domain.model.NightEventId

/**
 * The night detail, connected to its ViewModel. [onBack] and [onPlayEvent] (a row tapped: the
 * event the player starts on) go out to the app, which navigates; [onShare] hands a file to the
 * system's share sheet.
 */
@Composable
public fun NightDetailRoute(
    viewModel: NightDetailViewModel,
    onBack: () -> Unit,
    onPlayEvent: (NightEventId) -> Unit,
    onShare: (ShareRequest) -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val share = (state as? NightDetailUiState.Loaded)?.share
    LaunchedEffect(share) {
        if (share != null) {
            onShare(share)
            viewModel.onShared()
        }
    }
    NightDetailScreen(
        state = state,
        onBack = onBack,
        onRetry = viewModel::retry,
        onFilterSelected = viewModel::onFilterSelected,
        onPlayEvent = onPlayEvent,
        onExportReport = viewModel::onExportReport,
        onShareClip = viewModel::onShareClip,
        onAlertDismissed = viewModel::onAlertDismissed
    )
}
