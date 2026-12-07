package com.dardan.sleepguard.feature.update

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle

/**
 * The update gate over the app when one is due; nothing otherwise. [onUpdate] opens the store's
 * page. Back is Not Now for a recommended update; for a required one it leaves ([onLeave]), as
 * nothing beneath may be used.
 */
@Composable
public fun UpdateGateRoute(viewModel: UpdateGateViewModel, appName: String, onUpdate: () -> Unit, onLeave: () -> Unit) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val required = state == UpdateGateUiState.Required
    if (state == UpdateGateUiState.Hidden) return
    BackHandler { if (required) onLeave() else viewModel.onLater() }
    UpdateGateScreen(required, appName, onUpdate, onLater = viewModel::onLater)
}
