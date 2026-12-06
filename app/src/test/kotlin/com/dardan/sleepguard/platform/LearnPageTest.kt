package com.dardan.sleepguard.platform

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import androidx.browser.customtabs.CustomTabsIntent
import com.dardan.sleepguard.TestApplication
import com.dardan.sleepguard.core.designsystem.SleepGuardPalette
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowToast

@RunWith(RobolectricTestRunner::class)
@Config(application = TestApplication::class)
class LearnPageTest {
    private val activity = Robolectric.buildActivity(Activity::class.java).setup().get()

    @Test
    fun `the page opens in a Custom Tab at the brand's address`() {
        activity.openLearnPage("https://example.com/learn", SleepGuardPalette)

        val opened = assertNotNull(shadowOf(activity).nextStartedActivity)
        assertEquals(Intent.ACTION_VIEW, opened.action)
        assertEquals("https://example.com/learn", opened.dataString)
        assertTrue(opened.hasExtra(CustomTabsIntent.EXTRA_SESSION))
    }

    @Test
    fun `a phone with no browser says so`() {
        shadowOf(activity.application).checkActivities(true)

        activity.openLearnPage("https://example.com/learn", SleepGuardPalette)

        assertNull(shadowOf(activity).nextStartedActivity)
        assertEquals("No browser is installed to open this page.", ShadowToast.getTextOfLatestToast())
    }

    @Test
    fun `the app asks for no INTERNET permission`() {
        val info = activity.packageManager.getPackageInfo(activity.packageName, PackageManager.GET_PERMISSIONS)
        val requested = info.requestedPermissions.orEmpty()
        assertTrue(Manifest.permission.RECORD_AUDIO in requested) // the merged manifest is the one read
        assertFalse(Manifest.permission.INTERNET in requested)
    }
}
