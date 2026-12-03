package com.dardan.sleepguard

import android.content.Intent
import android.net.Uri
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createEmptyComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import kotlin.test.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** The real Activity, application and navigation, driven by this brand's deep link. */
@RunWith(RobolectricTestRunner::class)
class MainActivityTest {
    @get:Rule
    val compose = createEmptyComposeRule()

    private fun link(path: String) = Intent(Intent.ACTION_VIEW, Uri.parse("${BuildConfig.DEEP_LINK_SCHEME}://$path"))
        .setClass(ApplicationProvider.getApplicationContext(), MainActivity::class.java)

    @Test
    fun `a night link opens that night with History beneath, and Back leaves the app from History`() {
        ActivityScenario.launch<MainActivity>(link("night/no-such-night")).use { scenario ->
            compose.onNodeWithText("Night not found").assertIsDisplayed()

            compose.onNodeWithText("Back").performClick()
            compose.onNodeWithText("Sessions").assertIsDisplayed()

            scenario.onActivity { it.onBackPressedDispatcher.onBackPressed() }
            scenario.onActivity { assertTrue(it.isFinishing) }
        }
    }
}
