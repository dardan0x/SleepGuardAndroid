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
        onOpenBatterySettings = { calls += "battery settings" },
        onFinish = { calls += "finish $it" }
    )

    private fun show(page: OnboardingPage, permission: OnboardingPermission = OnboardingPermission.NOT_ASKED) {
        val pages = OnboardingPages(hasHealth = true, hasNotifications = true, hasBattery = true)
        val state = OnboardingUiState(
            pages.pages,
            page,
            pages.showsSkip(on = page),
            pages.showsBack(on = page),
            mapOf(page to permission)
        )
        compose.setContent { SleepGuardTheme(SleepGuardPalette) { OnboardingScreen(state, "SleepGuard", actions) } }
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
    fun `the Health page asks Health Connect, or skips`() {
        show(OnboardingPage.HEALTH)
        compose.onNodeWithText("All health data stays on your device").assertIsDisplayed()
        compose.onNodeWithText("Connect to Health Connect").performClick()
        compose.onNodeWithText("Skip for now").performClick()
        assertEquals(listOf("request", "next"), calls)
    }

    @Test
    fun `a granted Health page says it's connected, and its button moves on through the ViewModel`() {
        show(OnboardingPage.HEALTH, OnboardingPermission.GRANTED)
        compose.onNodeWithText("Health Connect connected").performClick()
        assertEquals(listOf("request"), calls)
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
    fun `the notifications page asks, or moves on`() {
        show(OnboardingPage.NOTIFICATIONS)
        compose.onNodeWithText("Allow notifications").performClick()
        compose.onNodeWithText("Maybe later").performClick()
        assertEquals(listOf("request", "next"), calls)
    }

    @Test
    fun `the battery page names the app and opens the battery settings`() {
        show(OnboardingPage.BATTERY)
        compose.onNodeWithText("Let SleepGuard run in the background", substring = true).assertIsDisplayed()
        compose.onNodeWithText("Open battery settings").performClick()
        compose.onNodeWithText("Maybe later").performClick()
        assertEquals(listOf("battery settings", "next"), calls)
    }

    @Test
    fun `an unrestricted battery says so and moves on`() {
        show(OnboardingPage.BATTERY, OnboardingPermission.GRANTED)
        compose.onNodeWithText("Battery unrestricted").performClick()
        assertEquals(listOf("next"), calls)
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
