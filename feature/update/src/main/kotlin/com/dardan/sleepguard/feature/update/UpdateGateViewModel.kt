package com.dardan.sleepguard.feature.update

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dardan.sleepguard.core.domain.common.suspendRunCatching
import com.dardan.sleepguard.core.domain.config.AppConfig
import com.dardan.sleepguard.core.domain.config.UpdateStatus
import com.dardan.sleepguard.core.domain.port.PreferencesStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * Remote config's update thresholds against the running [version] (iOS's `UpdateGateView`).
 * Not Now puts the prompt off for that recommended version, as iOS's `lastSoftUpdatePromptVersion`
 * does; it hides at once, even if that can't be stored (then it comes back at the next launch).
 */
public class UpdateGateViewModel(
    config: Flow<AppConfig>,
    private val preferences: PreferencesStore,
    private val version: String
) : ViewModel() {
    /** The version put off in this launch. */
    private val putOff = MutableStateFlow<String?>(null)

    public val uiState: StateFlow<UpdateGateUiState> =
        combine(config, preferences.observe(), putOff) { config, stored, putOff ->
            val gate = config.updateGate
            when (gate.status(version)) {
                UpdateStatus.REQUIRED -> UpdateGateUiState.Required

                UpdateStatus.RECOMMENDED ->
                    if (gate.recommendedVersion in setOf(putOff, stored.lastSoftUpdatePromptVersion)) {
                        UpdateGateUiState.Hidden
                    } else {
                        UpdateGateUiState.Recommended(gate.recommendedVersion)
                    }

                UpdateStatus.CURRENT -> UpdateGateUiState.Hidden
            }
        }
            // A prompt nobody asked for: if what it reads can't be read, it doesn't show.
            .catch { emit(UpdateGateUiState.Hidden) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(KEEP_ALIVE_MS), UpdateGateUiState.Hidden)

    /** Not Now: the recommended update isn't asked for again. */
    public fun onLater() {
        val shown = uiState.value as? UpdateGateUiState.Recommended ?: return
        putOff.value = shown.version
        viewModelScope.launch {
            suspendRunCatching { preferences.update { it.copy(lastSoftUpdatePromptVersion = shown.version) } }
        }
    }

    private companion object {
        const val KEEP_ALIVE_MS = 5_000L
    }
}
