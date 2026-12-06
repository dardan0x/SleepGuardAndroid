package com.dardan.sleepguard.core.domain.profile

import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import org.junit.Test

/** SleepCore's `SleepProfileTests` and `profilePromptRule`, with their expected values. */
class SleepProfileTest {
    @Test
    fun `completion counts only fields that can be empty`() {
        var profile = SleepProfile()
        assertEquals(0.0, profile.completion)
        profile = profile.copy(firstName = "Sam", birthYear = 1990, caffeine = SleepProfile.Caffeine.HEAVY)
        assertEquals(2.0 / 9.0, profile.completion, 0.0001)
        profile = profile.copy(firstName = "")
        assertEquals(1.0 / 9.0, profile.completion, 0.0001)
    }

    @Test
    fun `age and hobbies`() {
        assertEquals(36, SleepProfile(birthYear = 1990).age(2026))
        assertNull(SleepProfile().age(2026))
        assertEquals(listOf("reading", "running"), SleepProfile.hobbies("reading, running ,, "))
    }

    @Test
    fun `the profile prompt rule`() {
        assertTrue(
            ProfilePrompt.shouldShow(fullNights = 3, completion = 0.2, dismissCount = 0, roll = 0.99, coin = true)
        )
        assertFalse(
            ProfilePrompt.shouldShow(fullNights = 2, completion = 0.2, dismissCount = 0, roll = 0.0, coin = true)
        )
        assertFalse(
            ProfilePrompt.shouldShow(fullNights = 3, completion = 0.5, dismissCount = 0, roll = 0.0, coin = true)
        )
        assertFalse(
            ProfilePrompt.shouldShow(fullNights = 3, completion = 0.2, dismissCount = 0, roll = 0.0, coin = false)
        )
        assertTrue(
            ProfilePrompt.shouldShow(fullNights = 3, completion = 0.2, dismissCount = 2, roll = 0.2, coin = true)
        )
        assertFalse(
            ProfilePrompt.shouldShow(fullNights = 3, completion = 0.2, dismissCount = 2, roll = 0.3, coin = true)
        )
    }
}
