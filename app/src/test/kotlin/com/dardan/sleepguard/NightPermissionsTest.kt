package com.dardan.sleepguard

import android.Manifest
import com.dardan.sleepguard.core.domain.onboarding.OnboardingPage
import com.dardan.sleepguard.platform.NightPermissions
import kotlin.test.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** On the target SDK (Android 13 and later), the notification is a permission too. */
@RunWith(RobolectricTestRunner::class)
class NightPermissionsTest {
    @Test
    fun `a night asks for the microphone and the notification`() {
        assertEquals(
            listOf(Manifest.permission.RECORD_AUDIO, Manifest.permission.POST_NOTIFICATIONS),
            NightPermissions.night
        )
    }

    @Test
    fun `onboarding asks for each on its own page`() {
        assertEquals(
            mapOf(
                OnboardingPage.MICROPHONE to Manifest.permission.RECORD_AUDIO,
                OnboardingPage.NOTIFICATIONS to Manifest.permission.POST_NOTIFICATIONS
            ),
            NightPermissions.onboarding
        )
    }
}
