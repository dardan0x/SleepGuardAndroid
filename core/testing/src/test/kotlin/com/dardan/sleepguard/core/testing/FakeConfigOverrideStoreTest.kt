package com.dardan.sleepguard.core.testing

import com.dardan.sleepguard.core.domain.port.ConfigOverrideStore

class FakeConfigOverrideStoreTest : ConfigOverrideStoreContract() {
    override fun createStore(): ConfigOverrideStore = FakeConfigOverrideStore()
}
