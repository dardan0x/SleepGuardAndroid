package com.dardan.sleepguard.core.domain.port

import com.dardan.sleepguard.core.domain.interrupter.CustomMelodies
import com.dardan.sleepguard.core.domain.interrupter.MelodyTake
import kotlin.time.Duration
import kotlinx.coroutines.flow.Flow

/**
 * Records a sound of one's own for the Snore Interrupter, one take at a time (SleepGuard's
 * `MelodyRecording`). Implemented by `:adapter:melodies`. One per Record page; its owner
 * calls [discard] when the page closes.
 */
public interface MelodyRecorder {
    /**
     * Records a new take while collected, replacing an earlier one, and emits its length as it
     * grows. It completes by itself at [CustomMelodies.MAX_RECORDING_DURATION]; cancelling the
     * collection stops it early. Either way the take is kept for [take]. Throws
     * `AudioCaptureException` when the microphone can't start.
     */
    public fun record(): Flow<Duration>

    /** The last take once its recording ended; `null` before one, and after [discard]. */
    public suspend fun take(): MelodyTake?

    /** Deletes the take. */
    public suspend fun discard()
}
