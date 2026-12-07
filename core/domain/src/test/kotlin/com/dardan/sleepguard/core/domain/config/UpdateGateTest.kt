package com.dardan.sleepguard.core.domain.config

import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import org.junit.Test

/** iOS's `isVersionLower(than:)` and `UpdateGateView.state`; iOS has no tests of its own for them. */
class UpdateGateTest {
    @Test
    fun `versions compare part by part, as numbers`() {
        assertTrue(isLower("1.4.0", "1.5.0"))
        assertTrue(isLower("1.9.0", "1.10.0"))
        assertTrue(isLower("0.1.0", "1.0.0"))
        assertFalse(isLower("1.5.0", "1.4.0"))
        assertFalse(isLower("2.0.0", "1.99.99"))
    }

    @Test
    fun `an equal version isn't lower`() {
        assertFalse(isLower("1.4.0", "1.4.0"))
    }

    @Test
    fun `a missing part reads as zero`() {
        assertFalse(isLower("1.4", "1.4.0"))
        assertFalse(isLower("1.4.0", "1.4"))
        assertTrue(isLower("1.4", "1.4.1"))
    }

    @Test
    fun `a part that isn't a number reads as zero`() {
        assertTrue(isLower("1.x.0", "1.1.0"))
        assertFalse(isLower("1.0.0", "1.beta"))
    }

    @Test
    fun `below the minimum is required, below the recommended is recommended, else current`() {
        val gate = UpdateGate(minimumVersion = "1.2.0", recommendedVersion = "1.5.0")
        assertEquals(UpdateStatus.REQUIRED, gate.status("1.1.9"))
        assertEquals(UpdateStatus.RECOMMENDED, gate.status("1.2.0"))
        assertEquals(UpdateStatus.RECOMMENDED, gate.status("1.4.9"))
        assertEquals(UpdateStatus.CURRENT, gate.status("1.5.0"))
    }

    @Test
    fun `no gate asks nothing of any version`() {
        assertEquals(UpdateStatus.CURRENT, UpdateGate.NONE.status("0.1.0"))
        assertEquals(UpdateStatus.CURRENT, UpdateGate.NONE.status("0.0.0"))
    }
}
