package com.dardan.sleepguard.feature.onboarding

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.isHeading
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.dardan.sleepguard.core.designsystem.SleepGuardPalette
import com.dardan.sleepguard.core.designsystem.SleepGuardTheme
import com.dardan.sleepguard.core.domain.onboarding.OnboardingPage
import com.dardan.sleepguard.core.domain.onboarding.OnboardingPages
import kotlin.test.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** On a phone's screen: a page is laid out for one, the buttons at the bottom. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w411dp-h891dp")
class OnboardingScreenTest {
    @get:Rule
    val compose = createComposeRule()

    private val calls = mutableListOf<String>()
    private val actions = OnboardingActions(
        onNext = { calls += "next" },
        onSkip = { calls += "skip" },
        onBack = { calls += "back" },
        onPageShown = { calls += "shown $it" },
        onRequestPermission = { calls += "request" },
        onFinish = { calls += "finish $it" }
    )

    private fun show(page: OnboardingPage, microphone: OnboardingPermission = OnboardingPermission.NOT_ASKED) {
        val pages = OnboardingPages(hasHealth = false)
        val state = OnboardingUiState(
            pages.pages,
            page,
            pages.showsSkip(on = page),
            pages.showsBack(on = page),
            mapOf(OnboardingPage.MICROPHONE to microphone)
        )
        compose.setContent { SleepGuardTheme(SleepGuardPalette) { OnboardingScreen(state, actions) } }
        compose.waitForIdle()
        calls.clear()
    }

    @Test
    fun `the welcome page moves on, and skip goes to the end`() {
        show(OnboardingPage.WELCOME)
        compose.onNode(isHeading()).assertIsDisplayed()
        compose.onNodeWithText("Let's do this").performClick()
        compose.onNodeWithText("Skip").performClick()
        compose.onNodeWithText("Back").assertIsNotEnabled()
        assertEquals(listOf("next", "skip"), calls)
    }

    @Test
    fun `a middle page offers back`() {
        show(OnboardingPage.PRIVACY)
        compose.onNodeWithText("We're not that\nkind of app").assertIsDisplayed()
        compose.onNodeWithText("Back").performClick()
        compose.onNodeWithText("I trust you").performClick()
        assertEquals(listOf("back", "next"), calls)
    }

    @Test
    fun `the microphone page asks, or skips`() {
        show(OnboardingPage.MICROPHONE)
        compose.onNodeWithText("Yes, listen to my snoring").performClick()
        compose.onNodeWithText("I snore in private").performClick()
        assertEquals(listOf("request", "next"), calls)
    }

    @Test
    fun `a granted microphone says it's ready`() {
        show(OnboardingPage.MICROPHONE, OnboardingPermission.GRANTED)
        compose.onNodeWithText("Microphone ready").assertIsDisplayed()
    }

    @Test
    fun `the last page starts a night or browses, without skip`() {
        show(OnboardingPage.START)
        compose.onNodeWithText("Skip").assertDoesNotExist()
        compose.onNodeWithText("Start Recording").performClick()
        compose.onNodeWithText("Just browsing (for now)").performClick()
        assertEquals(listOf("finish START_RECORDING", "finish BROWSE"), calls)
    }
}
