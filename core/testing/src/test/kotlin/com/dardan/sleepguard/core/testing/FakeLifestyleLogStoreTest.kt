package com.dardan.sleepguard.core.testing

import com.dardan.sleepguard.core.domain.port.LifestyleLogStore

class FakeLifestyleLogStoreTest : LifestyleLogStoreContract() {
    override fun createStore(): LifestyleLogStore = FakeLifestyleLogStore()
}
