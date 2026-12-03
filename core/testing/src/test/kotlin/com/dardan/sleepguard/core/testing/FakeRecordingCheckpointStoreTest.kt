package com.dardan.sleepguard.core.testing

import com.dardan.sleepguard.core.domain.port.RecordingCheckpointStore

class FakeRecordingCheckpointStoreTest : RecordingCheckpointStoreContract() {
    override fun createStore(): RecordingCheckpointStore = FakeRecordingCheckpointStore()
}
