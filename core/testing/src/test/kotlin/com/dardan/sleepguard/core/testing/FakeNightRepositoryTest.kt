package com.dardan.sleepguard.core.testing

import com.dardan.sleepguard.core.domain.port.NightRepository

/** The fake keeps the same promises as the Room adapter (RoomNightRepositoryTest). */
class FakeNightRepositoryTest : NightRepositoryContract() {
    override fun createRepository(): NightRepository = FakeNightRepository()
}
