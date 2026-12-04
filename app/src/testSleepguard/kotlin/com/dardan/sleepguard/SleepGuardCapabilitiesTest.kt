package com.dardan.sleepguard

import kotlin.test.assertNotNull
import org.junit.Test

/** SleepGuard has Health Connect (brands.md). */
class SleepGuardCapabilitiesTest {
    @Test
    fun `SleepGuard has a health store and its access screen`() {
        assertNotNull(Brand.configuration.health)
    }
}
