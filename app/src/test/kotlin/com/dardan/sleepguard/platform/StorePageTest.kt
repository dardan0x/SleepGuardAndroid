package com.dardan.sleepguard.platform

import android.app.Activity
import android.content.ComponentName
import android.content.Intent
import android.content.IntentFilter
import com.dardan.sleepguard.TestApplication
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(application = TestApplication::class)
class StorePageTest {
    private val activity = Robolectric.buildActivity(Activity::class.java).setup().get()

    @Test
    fun `the Play Store opens at the app's page`() {
        activity.openStorePage()

        val opened = assertNotNull(shadowOf(activity).nextStartedActivity)
        assertEquals(Intent.ACTION_VIEW, opened.action)
        assertEquals("market://details?id=${activity.packageName}", opened.dataString)
    }

    @Test
    fun `without the Play Store, the store's web page opens`() {
        shadowOf(activity.application).checkActivities(true)
        val browser = ComponentName("browser", "browser.Web")
        val pages = IntentFilter(Intent.ACTION_VIEW).apply {
            addCategory(Intent.CATEGORY_DEFAULT)
            addDataScheme("https")
        }
        shadowOf(activity.packageManager).apply {
            addActivityIfNotPresent(browser)
            addIntentFilterForActivity(browser, pages)
        }

        activity.openStorePage()

        val opened = assertNotNull(shadowOf(activity).nextStartedActivity)
        assertEquals("https://play.google.com/store/apps/details?id=${activity.packageName}", opened.dataString)
    }

    @Test
    fun `with neither, nothing opens and nothing breaks`() {
        shadowOf(activity.application).checkActivities(true)

        activity.openStorePage()

        assertNull(shadowOf(activity).nextStartedActivity)
    }
}
