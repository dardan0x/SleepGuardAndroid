package com.dardan.sleepguard.core.testing

import com.dardan.sleepguard.core.domain.port.ProfileStore

class FakeProfileStoreTest : ProfileStoreContract() {
    override fun createStore(): ProfileStore = FakeProfileStore()
}
