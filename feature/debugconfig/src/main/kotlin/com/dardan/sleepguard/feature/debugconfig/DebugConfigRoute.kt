package com.dardan.sleepguard.feature.debugconfig

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle

/** Debug Config, connected to its ViewModel. [version] is the running app's, shown beside the update gate. */
@Composable
public fun DebugConfigRoute(viewModel: DebugConfigViewModel, version: String) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    DebugConfigScreen(
        state,
        version,
        DebugConfigActions(
            onFlagChanged = viewModel::onFlagChanged,
            onTabVisibleChanged = viewModel::onTabVisibleChanged,
            onTabOrderChanged = viewModel::onTabOrderChanged,
            onLearnChanged = viewModel::onLearnChanged,
            onMockRecommendedUpdate = viewModel::onMockRecommendedUpdate,
            onMockRequiredUpdate = viewModel::onMockRequiredUpdate,
            onClearUpdateGate = viewModel::onClearUpdateGate,
            onResetAll = viewModel::onResetAll,
            onRetry = viewModel::onRetry
        )
    )
}
