package com.dardan.sleepguard.feature.recording

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dardan.sleepguard.core.domain.recording.NightRecorder
import com.dardan.sleepguard.core.domain.recording.RecordingDelay
import java.time.Clock
import java.time.Instant
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

/**
 * The start delay: seconds left until the night starts. The wait itself runs in the
 * recording service ([NightRecorder.run]), so it goes on with the screen off; this only
 * shows it, and sends Start now and Cancel.
 */
public class CountdownViewModel(private val recorder: NightRecorder, clock: Clock) : ViewModel() {
    /** Seconds left; 0 once the night has started. */
    public val seconds: StateFlow<Int> = combine(recorder.state, clock.ticks(), ::secondsLeft)
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(KEEP_ALIVE_MS),
            initialValue = secondsLeft(recorder.state.value, clock.instant())
        )

    public fun onStartNow() {
        recorder.startNow()
    }

    public fun onCancel() {
        recorder.cancel()
    }
}

private fun secondsLeft(state: NightRecorder.State, now: Instant): Int =
    (state as? NightRecorder.State.Waiting)?.let { RecordingDelay.secondsLeft(it.target, now) } ?: 0

/** Keeps a screen's state observed across a configuration change (presentation-layer.md). */
internal const val KEEP_ALIVE_MS = 5_000L
