package com.dardan.sleepguard.core.domain.settings

import com.dardan.sleepguard.core.domain.detection.DetectionSensitivity
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** SleepCore's `SleepPreferences` and `StorageLimits` (SleepGuardShared c20f796): defaults and options. */
class SleepPreferencesTest {
    @Test
    fun `the defaults are SleepCore's`() {
        val preferences = SleepPreferences()
        assertEquals(DetectionSensitivity.MEDIUM, preferences.sensitivity)
        assertEquals(false, preferences.detectSleepTalking)
        assertEquals(true, preferences.limitStorage)
        assertEquals(500, preferences.storageLimitMegabytes)
        assertEquals(true, preferences.limitDays)
        assertEquals(30, preferences.maxDays)
        assertEquals(0, preferences.recordingDelayMinutes)
        assertEquals(false, preferences.hasCompletedOnboarding)
    }

    @Test
    fun `the storage choices are SleepCore's, and include the defaults`() {
        assertEquals(listOf(100, 250, 500, 1000, 2000), StorageLimits.megabyteOptions)
        assertEquals(listOf(7, 14, 30, 60, 90), StorageLimits.dayOptions)
        assertTrue(StorageLimits.DEFAULT_MEGABYTES in StorageLimits.megabyteOptions)
        assertTrue(StorageLimits.DEFAULT_DAYS in StorageLimits.dayOptions)
    }

    @Test
    fun `a limit that is on is given to the plan, one that is off is null`() {
        val on = SleepPreferences(storageLimitMegabytes = 250, maxDays = 14)
        assertEquals(14, on.maxDaysLimit)
        assertEquals(250, on.maxMegabytesLimit)

        val off = on.copy(limitStorage = false, limitDays = false)
        assertNull(off.maxDaysLimit)
        assertNull(off.maxMegabytesLimit)
    }

    @Test
    fun `a limit of zero is a programmer error`() {
        assertFailsWith<IllegalArgumentException> { SleepPreferences(storageLimitMegabytes = 0) }
        assertFailsWith<IllegalArgumentException> { SleepPreferences(maxDays = 0) }
        assertFailsWith<IllegalArgumentException> { SleepPreferences(recordingDelayMinutes = 20) }
    }
}
