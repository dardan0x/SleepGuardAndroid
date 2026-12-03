package com.dardan.sleepguard.core.domain.port

import com.dardan.sleepguard.core.domain.model.Night

/**
 * The night in progress, kept on disk while recording so a crash, a kill in the
 * background or a dead battery doesn't lose it. Holds at most one night; cleared
 * once that night is saved or discarded.
 */
public interface RecordingCheckpointStore {
    /**
     * Replaces the checkpoint with [night] (its end is the checkpoint time), atomically.
     * Throws [java.io.IOException] when the write fails; the previous checkpoint stays.
     */
    public suspend fun save(night: Night)

    /** The checkpointed night, or `null` when there is none or it can't be read (nothing to recover). */
    public suspend fun load(): Night?

    public suspend fun clear()
}
