package com.dardan.sleepguard

import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import org.junit.Test

/** Lite has no Health Connect, and doesn't even link its adapter (brands.md). */
class LiteCapabilitiesTest {
    @Test
    fun `Lite has no health store, and no Health Connect code in the app`() {
        assertNull(Brand.configuration.health)
        assertFailsWith<ClassNotFoundException> { Class.forName("com.dardan.sleepguard.adapter.health.HealthAdapters") }
    }
}
