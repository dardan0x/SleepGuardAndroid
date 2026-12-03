package com.dardan.sleepguard.feature.recording

import androidx.lifecycle.ViewModel
import com.dardan.sleepguard.core.domain.recording.RecordingDelay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * Before a night: the start delay, then Start, which asks for the microphone (and the
 * notification) and checks the charger first, as the iOS prestart does. The app
 * starts the night when [PrestartUiState.startWithDelay] is set.
 */
public class PrestartViewModel(
    /** Plugged in or full: a night on battery may not last. */
    private val isCharging: () -> Boolean
) : ViewModel() {
    private val state = MutableStateFlow(PrestartUiState())
    public val uiState: StateFlow<PrestartUiState> = state.asStateFlow()

    public fun onDelaySelected(minutes: Int) {
        state.update { it.copy(delayMinutes = RecordingDelay.valid(minutes)) }
    }

    /** Start: the permissions first. */
    public fun onStart() {
        state.update { it.copy(requestingPermissions = true) }
    }

    /** The system's answer; only the microphone is required. */
    public fun onPermissionsResult(microphoneGranted: Boolean) {
        state.update {
            val alert = when {
                !microphoneGranted -> PrestartAlert.MICROPHONE
                !isCharging() -> PrestartAlert.CHARGING
                else -> null
            }
            it.copy(
                requestingPermissions = false,
                alert = alert,
                startWithDelay = it.delayMinutes.takeIf {
                    alert ==
                        null
                }
            )
        }
    }

    public fun onStartAnyway() {
        state.update { it.copy(alert = null, startWithDelay = it.delayMinutes) }
    }

    public fun onAlertDismissed() {
        state.update { it.copy(alert = null) }
    }

    /** The app started the night. */
    public fun onNightStarted() {
        state.update { it.copy(startWithDelay = null) }
    }
}

public data class PrestartUiState(
    val delayMinutes: Int = 0,
    /** The screen asks the system for the permissions, then reports back. */
    val requestingPermissions: Boolean = false,
    val alert: PrestartAlert? = null,
    /** Set once everything is in place: the app starts the night with this delay. */
    val startWithDelay: Int? = null
)

public enum class PrestartAlert {
    /** Not allowed: open Settings, or cancel. */
    MICROPHONE,

    /** Not charging: start anyway, or cancel. */
    CHARGING
}
