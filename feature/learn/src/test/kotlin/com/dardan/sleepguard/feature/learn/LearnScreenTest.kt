package com.dardan.sleepguard.feature.learn

import androidx.compose.ui.test.assertHasClickAction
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
class LearnScreenTest {
    @get:Rule
    val compose = createComposeRule()

    private val opened = mutableListOf<String>()

    private fun show(url: String?) = compose.setContent {
        SleepGuardTheme(SleepGuardPalette) { LearnScreen(url, onOpen = { opened += it }) }
    }

    @Test
    fun `without a page, the tab says there is no content and offers nothing to open`() {
        show(null)
        compose.onNodeWithText("Learn").assertExists()
        compose.onNodeWithText("No content available.").assertExists()
        compose.onNodeWithText("Open Learn").assertDoesNotExist()
    }

    @Test
    fun `with a page, Open Learn hands its address to the app`() {
        show("https://example.com/learn")
        compose.onNodeWithText("No content available.").assertDoesNotExist()
        compose.onNodeWithText("Open Learn").assertHasClickAction().performClick()
        assertEquals(listOf("https://example.com/learn"), opened)
    }
}
