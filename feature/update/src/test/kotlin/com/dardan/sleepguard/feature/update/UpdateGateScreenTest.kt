package com.dardan.sleepguard.feature.update

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isHeading
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.dardan.sleepguard.core.designsystem.SleepGuardPalette
import com.dardan.sleepguard.core.designsystem.SleepGuardTheme
import kotlin.test.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class UpdateGateScreenTest {
    @get:Rule
    val compose = createComposeRule()

    private val calls = mutableListOf<String>()

    private fun show(required: Boolean) = compose.setContent {
        SleepGuardTheme(SleepGuardPalette) {
            UpdateGateScreen(required, "SleepGuard", onUpdate = { calls += "update" }, onLater = { calls += "later" })
        }
    }

    @Test
    fun `a required update says so, names the app, and offers only Update Now`() {
        show(required = true)
        compose.onNode(hasText("Update Required") and isHeading()).assertIsDisplayed()
        compose.onNodeWithText("This version is no longer supported. Please update to keep using SleepGuard.")
            .assertIsDisplayed()
        compose.onNodeWithText("Not Now").assertDoesNotExist()

        compose.onNodeWithText("Update Now").performClick()
        assertEquals(listOf("update"), calls)
    }

    @Test
    fun `a recommended update can be put off`() {
        show(required = false)
        compose.onNodeWithText("Update Available").assertIsDisplayed()
        compose.onNodeWithText("A new version of SleepGuard is available with improvements and fixes.")
            .assertIsDisplayed()

        compose.onNodeWithText("Not Now").performClick()
        compose.onNodeWithText("Update Now").performClick()
        assertEquals(listOf("later", "update"), calls)
    }
}
