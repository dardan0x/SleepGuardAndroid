package com.dardan.sleepguard.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dardan.sleepguard.core.domain.common.suspendRunCatching
import com.dardan.sleepguard.core.domain.config.AppConfig
import com.dardan.sleepguard.core.domain.config.FeatureFlag
import com.dardan.sleepguard.core.domain.detection.DetectionSensitivity
import com.dardan.sleepguard.core.domain.port.HealthStore
import com.dardan.sleepguard.core.domain.port.NightRepository
import com.dardan.sleepguard.core.domain.port.PreferencesStore
import com.dardan.sleepguard.core.domain.settings.SleepPreferences
import com.dardan.sleepguard.core.domain.usecase.DeleteNightsUseCase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * The user's settings, live from the store: each change is written at once and shows when
 * the store has it. Deleting all recordings, or making a storage limit stricter (turning it
 * on or lowering it: the sweep then deletes old audio), asks first; a failure is an alert.
 * A Health switch turns on only once Health Connect allows the app, as on iOS. The briefing's
 * switch shows only while remote config has the briefing ([FeatureFlag.SLEEP_BRIEFING]), as on iOS.
 */
public class SettingsViewModel(
    // A plain read and write: the port itself (domain-layer.md).
    private val preferences: PreferencesStore,
    // Only for the ids of every night to delete.
    private val nights: NightRepository,
    // Records and clips: two ports, so a use case.
    private val deleteNights: DeleteNightsUseCase,
    /** `null` in an app without a health store: no Health switches. */
    private val health: HealthStore?,
    config: Flow<AppConfig>
) : ViewModel() {
    private val access = MutableStateFlow<SettingsAccess?>(null)
    private val alert = MutableStateFlow<SettingsAlert?>(null)
    private val askingHealth = MutableStateFlow<HealthSetting?>(null)

    public val uiState: StateFlow<SettingsUiState> =
        combine(
            preferences.observe(),
            access,
            alert,
            askingHealth,
            config.map { it.isEnabled(FeatureFlag.SLEEP_BRIEFING) }
        ) { stored, access, alert, asking, hasBriefing ->
            SettingsUiState(SettingsUiState.Content.Loaded(stored), access, alert, health != null, asking, hasBriefing)
        }.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(KEEP_ALIVE_MS),
            SettingsUiState(SettingsUiState.Content.Loading, hasHealth = health != null)
        )

    public fun onSensitivitySelected(sensitivity: DetectionSensitivity): Unit = save {
        it.copy(sensitivity = sensitivity)
    }

    public fun onSleepTalkingChanged(on: Boolean): Unit = save { it.copy(detectSleepTalking = on) }

    public fun onBriefingChanged(on: Boolean): Unit = save { it.copy(briefingEnabled = on) }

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

    /** A Health switch: off at once; on when Health Connect allows the app, after asking it if needed. */
    public fun onHealthSettingChanged(setting: HealthSetting, on: Boolean) {
        val store = health ?: return
        when {
            !on -> save { it.with(setting, false) }

            !store.isAvailable() -> alert.value = SettingsAlert.HealthUnavailable

            else -> viewModelScope.launch {
                // Unreachable reads as not allowed: Health Connect's screen asks.
                if (suspendRunCatching { store.canWrite() }.getOrDefault(false)) {
                    save { it.with(setting, true) }
                } else {
                    askingHealth.value = setting
                }
            }
        }
    }

    /** Health Connect's screen answered; the switch that asked stays off unless writing sleep is allowed. */
    public fun onHealthAccessResult(granted: Boolean) {
        val setting = askingHealth.value ?: return
        askingHealth.value = null
        if (granted) save { it.with(setting, true) }
    }

    /** The screen checked what the system allows (it can change in the system's settings). */
    public fun onAccessChecked(access: SettingsAccess) {
        this.access.value = access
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

            SettingsAlert.DeleteAllFailed, SettingsAlert.SaveFailed, SettingsAlert.HealthUnavailable, null -> Unit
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

private fun SleepPreferences.with(setting: HealthSetting, on: Boolean): SleepPreferences = when (setting) {
    HealthSetting.SYNC -> copy(syncToHealth = on)
    HealthSetting.ENHANCED_TRACKING -> copy(enhancedSleepTracking = on)
}

/** The settings shown, once read. */
private val SettingsUiState.stored: SleepPreferences?
    get() = (content as? SettingsUiState.Content.Loaded)?.preferences
