package com.dardan.sleepguard.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dardan.sleepguard.core.domain.common.suspendRunCatching
import com.dardan.sleepguard.core.domain.detection.DetectionSensitivity
import com.dardan.sleepguard.core.domain.port.NightRepository
import com.dardan.sleepguard.core.domain.port.PreferencesStore
import com.dardan.sleepguard.core.domain.settings.SleepPreferences
import com.dardan.sleepguard.core.domain.usecase.DeleteNightsUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * The user's settings, live from the store: each change is written at once and shows when
 * the store has it. Deleting all recordings asks first; a failure is an alert.
 */
public class SettingsViewModel(
    // A plain read and write: the port itself (domain-layer.md).
    private val preferences: PreferencesStore,
    // Only for the ids of every night to delete.
    private val nights: NightRepository,
    // Records and clips: two ports, so a use case.
    private val deleteNights: DeleteNightsUseCase
) : ViewModel() {
    private val microphone = MutableStateFlow<Boolean?>(null)
    private val alert = MutableStateFlow<SettingsAlert?>(null)

    public val uiState: StateFlow<SettingsUiState> =
        combine(preferences.observe(), microphone, alert) { stored, microphone, alert ->
            SettingsUiState(SettingsUiState.Content.Loaded(stored), microphone, alert)
        }.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(KEEP_ALIVE_MS),
            SettingsUiState(SettingsUiState.Content.Loading)
        )

    public fun onSensitivitySelected(sensitivity: DetectionSensitivity): Unit = save {
        it.copy(sensitivity = sensitivity)
    }

    public fun onSleepTalkingChanged(on: Boolean): Unit = save { it.copy(detectSleepTalking = on) }

    public fun onLimitStorageChanged(on: Boolean): Unit = save { it.copy(limitStorage = on) }

    public fun onStorageLimitSelected(megabytes: Int): Unit = save { it.copy(storageLimitMegabytes = megabytes) }

    public fun onLimitDaysChanged(on: Boolean): Unit = save { it.copy(limitDays = on) }

    public fun onMaxDaysSelected(days: Int): Unit = save { it.copy(maxDays = days) }

    /** The screen checked the microphone permission (it can change in the system's settings). */
    public fun onMicrophoneChecked(allowed: Boolean) {
        microphone.value = allowed
    }

    public fun onDeleteAllRequested() {
        alert.value = SettingsAlert.ConfirmDeleteAll
    }

    public fun onDeleteAllConfirmed() {
        alert.value = null
        viewModelScope.launch {
            suspendRunCatching { deleteNights(nights.observeSummaries().first().map { it.id }) }
                .onFailure { alert.value = SettingsAlert.DeleteAllFailed }
        }
    }

    public fun onAlertDismissed() {
        alert.value = null
    }

    private fun save(change: (SleepPreferences) -> SleepPreferences) {
        viewModelScope.launch {
            suspendRunCatching { preferences.update(change) }
                .onFailure { alert.value = SettingsAlert.SaveFailed }
        }
    }

    private companion object {
        /** Keeps the settings observed across a configuration change (presentation-layer.md). */
        const val KEEP_ALIVE_MS = 5_000L
    }
}
