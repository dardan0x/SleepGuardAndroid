package com.dardan.sleepguard.feature.recording

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dardan.sleepguard.core.domain.detection.AudioLevels
import com.dardan.sleepguard.core.domain.detection.DetectionState
import com.dardan.sleepguard.core.domain.recording.InterrupterStatus
import com.dardan.sleepguard.core.domain.recording.NightRecorder
import com.dardan.sleepguard.core.domain.recording.NightRecorder.Phase
import com.dardan.sleepguard.core.domain.rules.SaveRules
import java.time.Clock
import java.time.Instant
import kotlin.time.Duration
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

/**
 * The bedside clock's decisions over the live night, as the iOS app's: Stop before the
 * [SaveRules] minimum asks first; a microphone that never started is reported once; the
 * Snore Interrupter's melody can be stopped, or muted for the night.
 */
public class BedsideClockViewModel(
    private val recorder: NightRecorder,
    private val clock: Clock,
    private val saveRules: SaveRules = SaveRules.Standard
) : ViewModel() {
    private val askingToStop = MutableStateFlow(false)

    public val uiState: StateFlow<BedsideUiState> = combine(recorder.state, clock.ticks(), askingToStop, ::state)
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(KEEP_ALIVE_MS),
            initialValue = state(recorder.state.value, clock.instant(), askingToStop.value)
        )

    public val minimumMinutes: Int get() = saveRules.minimumDuration.inWholeMinutes.toInt()

    public fun onStop() {
        val start = (recorder.state.value as? NightRecorder.State.Recording)?.start ?: return
        if (saveRules.isLongEnough(clock.instant().since(start))) {
            recorder.stop(keep = true)
        } else {
            askingToStop.value = true
        }
    }

    public fun onKeepRecording() {
        askingToStop.value = false
    }

    /** Stopped before the minimum: the night is discarded. */
    public fun onStopAnyway() {
        askingToStop.value = false
        recorder.stop(keep = false)
    }

    public fun onStopMelody() {
        recorder.stopMelody()
    }

    public fun onMuteMelody() {
        recorder.muteMelody()
    }

    public fun onFailureAcknowledged() {
        recorder.acknowledgeFailure()
    }

    private fun state(night: NightRecorder.State, now: Instant, asking: Boolean): BedsideUiState {
        val recording = night as? NightRecorder.State.Recording
        val snapshot = recording?.snapshot
        val alert = when {
            recording?.phase == Phase.FAILED -> BedsideAlert.START_FAILED
            asking -> BedsideAlert.EARLY_STOP
            else -> null
        }
        return BedsideUiState(
            time = now,
            elapsed = recording?.let { now.since(it.start) } ?: Duration.ZERO,
            eventCount = snapshot?.eventCount ?: 0,
            db = snapshot?.db ?: AudioLevels.FLOOR_DB,
            snoreState = snapshot?.snoreState ?: DetectionState.NONE,
            canStop = recording?.phase == Phase.LISTENING,
            alert = alert,
            interrupter = recording?.interrupter
        )
    }
}

public data class BedsideUiState(
    val time: Instant,
    val elapsed: Duration,
    val eventCount: Int,
    /** The latest RMS level, dBFS. */
    val db: Float,
    val snoreState: DetectionState,
    val canStop: Boolean,
    val alert: BedsideAlert? = null,
    /** The Snore Interrupter: the banner while it may play, Stop and Mute while it plays; `null` without one. */
    val interrupter: InterrupterStatus? = null
)

public enum class BedsideAlert {
    /** Stopping now discards the night: keep recording, or stop anyway. */
    EARLY_STOP,

    /** The microphone never started. */
    START_FAILED
}
