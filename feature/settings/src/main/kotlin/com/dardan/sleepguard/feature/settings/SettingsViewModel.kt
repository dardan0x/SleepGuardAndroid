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
 * the store has it. Deleting all recordings, or making a storage limit stricter (turning it
 * on or lowering it: the sweep then deletes old audio), asks first; a failure is an alert.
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

    public fun onLimitStorageChanged(on: Boolean) {
        val stored = uiState.value.stored
        if (on && stored != null) {
            alert.value = SettingsAlert.ConfirmStorageLimit(stored.storageLimitMegabytes, turningOn = true)
        } else {
            save { it.copy(limitStorage = on) }
        }
    }

    public fun onStorageLimitSelected(megabytes: Int) {
        if (megabytes < (uiState.value.stored?.storageLimitMegabytes ?: megabytes)) {
            alert.value = SettingsAlert.ConfirmStorageLimit(megabytes)
        } else {
            save { it.copy(storageLimitMegabytes = megabytes) }
        }
    }

    public fun onLimitDaysChanged(on: Boolean) {
        val stored = uiState.value.stored
        if (on && stored != null) {
            alert.value = SettingsAlert.ConfirmDayLimit(stored.maxDays, turningOn = true)
        } else {
            save { it.copy(limitDays = on) }
        }
    }

    public fun onMaxDaysSelected(days: Int) {
        if (days < (uiState.value.stored?.maxDays ?: days)) {
            alert.value = SettingsAlert.ConfirmDayLimit(days)
        } else {
            save { it.copy(maxDays = days) }
        }
    }

    /** The screen checked the microphone permission (it can change in the system's settings). */
    public fun onMicrophoneChecked(allowed: Boolean) {
        microphone.value = allowed
    }

    public fun onDeleteAllRequested() {
        alert.value = SettingsAlert.ConfirmDeleteAll
    }

    /** The alert that is due was confirmed: everything is deleted, or the stricter limit is stored. */
    public fun onAlertConfirmed() {
        val asked = alert.value
        alert.value = null
        when (asked) {
            SettingsAlert.ConfirmDeleteAll -> viewModelScope.launch {
                suspendRunCatching { deleteNights(nights.observeSummaries().first().map { it.id }) }
                    .onFailure { alert.value = SettingsAlert.DeleteAllFailed }
            }

            is SettingsAlert.ConfirmStorageLimit -> save {
                it.copy(limitStorage = true, storageLimitMegabytes = asked.megabytes)
            }

            is SettingsAlert.ConfirmDayLimit -> save { it.copy(limitDays = true, maxDays = asked.days) }

            SettingsAlert.DeleteAllFailed, SettingsAlert.SaveFailed, null -> Unit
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

/** The settings shown, once read. */
private val SettingsUiState.stored: SleepPreferences?
    get() = (content as? SettingsUiState.Content.Loaded)?.preferences
