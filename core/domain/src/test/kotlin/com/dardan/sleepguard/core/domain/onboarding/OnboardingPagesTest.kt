package com.dardan.sleepguard.core.domain.onboarding

import com.dardan.sleepguard.core.domain.onboarding.OnboardingPage.BATTERY
import com.dardan.sleepguard.core.domain.onboarding.OnboardingPage.FEATURES
import com.dardan.sleepguard.core.domain.onboarding.OnboardingPage.HEALTH
import com.dardan.sleepguard.core.domain.onboarding.OnboardingPage.MICROPHONE
import com.dardan.sleepguard.core.domain.onboarding.OnboardingPage.NOTIFICATIONS
import com.dardan.sleepguard.core.domain.onboarding.OnboardingPage.PRIVACY
import com.dardan.sleepguard.core.domain.onboarding.OnboardingPage.START
import com.dardan.sleepguard.core.domain.onboarding.OnboardingPage.WELCOME
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** SleepCore's `OnboardingPagesTests` (SleepGuardShared c20f796), then Android's pages. */
class OnboardingPagesTest {
    @Test
    fun `health shows only with health`() {
        assertEquals(
            listOf(WELCOME, FEATURES, PRIVACY, HEALTH, MICROPHONE, START),
            OnboardingPages(hasHealth = true).pages
        )
        assertEquals(listOf(WELCOME, FEATURES, PRIVACY, MICROPHONE, START), OnboardingPages(hasHealth = false).pages)
    }

    @Test
    fun `next and previous follow the list`() {
        val pages = OnboardingPages(hasHealth = false)
        assertEquals(MICROPHONE, pages.next(after = PRIVACY))
        assertEquals(START, pages.next(after = START))
        assertEquals(PRIVACY, pages.previous(before = MICROPHONE))
        assertEquals(WELCOME, pages.previous(before = WELCOME))
        // A page the app doesn't show moves to the last.
        assertEquals(START, pages.next(after = HEALTH))
    }

    @Test
    fun `skip and back visibility`() {
        val pages = OnboardingPages(hasHealth = true)
        assertEquals(START, pages.last)
        assertTrue(pages.showsSkip(on = WELCOME))
        assertFalse(pages.showsSkip(on = START))
        assertFalse(pages.showsBack(on = WELCOME))
        assertTrue(pages.showsBack(on = HEALTH))
        assertFalse(pages.showsBack(on = START))
    }

    @Test
    fun `android's pages come after the microphone, before the last`() {
        val pages = OnboardingPages(hasHealth = false, hasNotifications = true, hasBattery = true)
        assertEquals(listOf(WELCOME, FEATURES, PRIVACY, MICROPHONE, NOTIFICATIONS, BATTERY, START), pages.pages)
        assertEquals(BATTERY, pages.next(after = NOTIFICATIONS))
        assertEquals(START, pages.next(after = BATTERY))
    }
}
