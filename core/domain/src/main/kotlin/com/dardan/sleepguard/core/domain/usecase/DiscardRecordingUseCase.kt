package com.dardan.sleepguard.core.domain.usecase

import com.dardan.sleepguard.core.domain.model.Night
import com.dardan.sleepguard.core.domain.port.ClipFileStore
import com.dardan.sleepguard.core.domain.port.RecordingCheckpointStore

/**
 * Throws a recorded night away: its clips, then its checkpoint. A use case because it
 * coordinates two ports in an order that matters: if the app dies in between, the
 * checkpoint is offered again and discarding again finishes the job.
 */
public class DiscardRecordingUseCase(
    private val checkpoints: RecordingCheckpointStore,
    private val clips: ClipFileStore
) {
    /** [night] is `null` when nothing was recorded (the microphone never started). */
    public suspend operator fun invoke(night: Night?) {
        if (night != null) clips.remove(night.events.mapNotNull { it.clipFileName })
        checkpoints.clear()
    }
}
