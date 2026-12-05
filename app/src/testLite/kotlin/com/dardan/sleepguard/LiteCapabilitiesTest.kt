package com.dardan.sleepguard

import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import org.junit.Test

/** Lite has no Health Connect or Snore Interrupter, and doesn't even link their adapters (brands.md). */
class LiteCapabilitiesTest {
    @Test
    fun `Lite has no health store, and no Health Connect code in the app`() {
        assertNull(Brand.configuration.health)
        assertFailsWith<ClassNotFoundException> { Class.forName("com.dardan.sleepguard.adapter.health.HealthAdapters") }
    }

    @Test
    fun `Lite has no Snore Interrupter, and no melody player in the app`() {
        assertNull(Brand.configuration.interrupter)
        assertFailsWith<ClassNotFoundException> {
            Class.forName("com.dardan.sleepguard.adapter.melodies.MelodyAdapters")
        }
    }
}
