package com.dardan.sleepguard.core.domain.recording

import com.dardan.sleepguard.core.domain.model.Night
import java.time.Instant

/** What [NightRecorder]'s intents ask of the night [NightRecorder.run] is running, in order. */
internal sealed interface RecorderCommand {
    data object StartNow : RecorderCommand

    data object Cancel : RecorderCommand

    data object StopMelody : RecorderCommand

    data object MuteMelody : RecorderCommand

    data class Stop(val end: Instant, val endReason: Night.EndReason, val keep: Boolean) : RecorderCommand
}
