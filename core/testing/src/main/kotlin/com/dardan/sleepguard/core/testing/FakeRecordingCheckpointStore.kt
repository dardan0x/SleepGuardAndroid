package com.dardan.sleepguard.core.testing

import com.dardan.sleepguard.core.domain.model.Night
import com.dardan.sleepguard.core.domain.port.RecordingCheckpointStore

/** Keeps the checkpoint in memory, and every night it was given, in order. */
public class FakeRecordingCheckpointStore(initial: Night? = null) : RecordingCheckpointStore {
    public var night: Night? = initial
        private set
    public val saved: MutableList<Night> = mutableListOf()
    public var clears: Int = 0
        private set

    override suspend fun save(night: Night) {
        this.night = night
        saved += night
    }

    override suspend fun load(): Night? = night

    override suspend fun clear() {
        night = null
        clears += 1
    }
}
