package com.dardan.sleepguard.core.testing

import com.dardan.sleepguard.core.domain.port.PreferencesStore

class FakePreferencesStoreTest : PreferencesStoreContract() {
    override fun createStore(): PreferencesStore = FakePreferencesStore()
}
