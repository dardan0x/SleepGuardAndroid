package com.dardan.sleepguard

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isHeading
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.junit4.v2.createEmptyComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** The real Activity, application and navigation, driven by this brand's deep links and the tab bar. */
@RunWith(RobolectricTestRunner::class)
class MainActivityTest {
    @get:Rule
    val compose = createEmptyComposeRule()

    private fun link(path: String) = Intent(Intent.ACTION_VIEW, Uri.parse("${BuildConfig.DEEP_LINK_SCHEME}://$path"))
        .setClass(ApplicationProvider.getApplicationContext(), MainActivity::class.java)

    private fun tab(label: String): SemanticsNodeInteraction = compose.onNode(hasText(label) and isSelectable())

    private fun title(text: String): SemanticsNodeInteraction = compose.onNode(hasText(text) and isHeading())

    @Test
    fun `a night link opens it over History, and Back goes to History, then Statistics, then leaves`() {
        ActivityScenario.launch<MainActivity>(link("night/no-such-night")).use { scenario ->
            compose.onNodeWithText("Night not found").assertIsDisplayed()
            tab("Sessions").assertIsSelected()

            compose.onNodeWithText("Back").performClick()
            title("Sessions").assertIsDisplayed()

            scenario.onActivity { it.onBackPressedDispatcher.onBackPressed() }
            tab("Statistics").assertIsSelected()
            title("Statistics").assertIsDisplayed()

            scenario.onActivity { it.onBackPressedDispatcher.onBackPressed() }
            scenario.onActivity { assertTrue(it.isFinishing) }
        }
    }

    @Test
    fun `the last 7 nights link opens them over the dashboard, and each tab keeps its place`() {
        ActivityScenario.launch<MainActivity>(link("last7nights")).use {
            title("Last 7 Nights").assertIsDisplayed()

            tab("Sessions").performClick()
            title("Sessions").assertIsDisplayed()

            tab("Statistics").performClick()
            title("Last 7 Nights").assertIsDisplayed()

            compose.onNodeWithText("Back").performClick()
            title("Statistics").assertIsDisplayed()
        }
    }

    @Test
    fun `Android hands every link the app parses to this Activity`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        for (path in listOf("night/some-id", "last7nights")) {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse("${BuildConfig.DEEP_LINK_SCHEME}://$path"))
                .setPackage(context.packageName)
            val handlers = context.packageManager.queryIntentActivities(intent, 0)
            assertEquals(MainActivity::class.java.name, handlers.singleOrNull()?.activityInfo?.name, path)
        }
    }
}
