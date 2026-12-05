package com.dardan.sleepguard

import kotlin.test.assertNotNull
import org.junit.Test

/** SleepGuard has Health Connect and the Snore Interrupter (brands.md). */
class SleepGuardCapabilitiesTest {
    @Test
    fun `SleepGuard has a health store and its access screen`() {
        assertNotNull(Brand.configuration.health)
    }

    @Test
    fun `SleepGuard has the Snore Interrupter`() {
        assertNotNull(Brand.configuration.interrupter)
    }
}
