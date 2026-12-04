package com.dardan.sleepguard.feature.nightdetail

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle

/** The player sheet's content: plays until closed; the app leaving the screen pauses it. */
@Composable
public fun PlayerRoute(viewModel: PlayerViewModel, onClose: () -> Unit) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LifecycleEventEffect(Lifecycle.Event.ON_STOP) { viewModel.onPause() }
    PlayerScreen(
        state = state,
        actions = PlayerActions(
            onToggle = viewModel::onTogglePlayback,
            onSkip = viewModel::onSkip,
            onSeek = viewModel::onSeek,
            onSelect = viewModel::onSelect,
            onEnhancedChange = viewModel::onEnhancedChange,
            onClose = onClose
        )
    )
}

/** What the player's controls ask for. */
internal data class PlayerActions(
    val onToggle: () -> Unit = {},
    val onSkip: (forward: Boolean) -> Unit = {},
    val onSeek: (Double) -> Unit = {},
    val onSelect: (Int) -> Unit = {},
    val onEnhancedChange: (Boolean) -> Unit = {},
    val onClose: () -> Unit = {}
)
