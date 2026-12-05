package com.dardan.sleepguard.core.testing

import com.dardan.sleepguard.core.domain.interrupter.MelodyTake
import com.dardan.sleepguard.core.domain.port.CustomMelodyStore

/** The fake keeps the contract the file adapter keeps. */
class FakeCustomMelodyStoreTest : CustomMelodyStoreContract() {
    override fun createStore(): CustomMelodyStore = FakeCustomMelodyStore()

    // Memory only: a relaunch is the same store.
    override fun reopen(store: CustomMelodyStore): CustomMelodyStore = store

    override fun newTake(): MelodyTake = FakeMelodyRecorder.TAKE
}
