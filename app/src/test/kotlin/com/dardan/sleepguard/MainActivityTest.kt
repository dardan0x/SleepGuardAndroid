package com.dardan.sleepguard

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasScrollToIndexAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isHeading
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.junit4.v2.createEmptyComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import com.dardan.sleepguard.core.domain.settings.SleepPreferences
import com.dardan.sleepguard.core.testing.FakePreferencesStore
import com.dardan.sleepguard.core.testing.Sample
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * The real Activity, application and navigation, driven by this brand's deep links and the tab
 * bar, on in-memory ports ([TestApplication]).
 */
@RunWith(RobolectricTestRunner::class)
@Config(application = TestApplication::class)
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
    fun `the Learn tab, without a page, shows iOS's empty state`() {
        ActivityScenario.launch(MainActivity::class.java).use {
            tab("Learn").performClick()
            title("Learn").assertIsDisplayed()
            compose.onNodeWithText("No content available.").assertIsDisplayed()
        }
    }

    @Test
    fun `the start link opens the prestart over the dashboard, and Cancel goes back to it`() {
        ActivityScenario.launch<MainActivity>(link("start")).use {
            title("Ready to track your sleep?").assertIsDisplayed()
            compose.onNodeWithText("Cancel").performClick()
            title("Statistics").assertIsDisplayed()
        }
    }

    @Test
    fun `tapping an event opens the player sheet over the night, and Close goes back to it`() {
        val graph = ApplicationProvider.getApplicationContext<TestApplication>().graph
        val night = Sample.night(events = listOf(Sample.event(at = 600.seconds)))
        runBlocking {
            graph.commitNight(night)
            // A past night opens the morning briefing; this test is about the player sheet.
            graph.infrastructure.preferences.update { it.copy(briefingEnabled = false) }
        }
        ActivityScenario.launch<MainActivity>(link("night/${night.id.value}")).use {
            val row = hasContentDescription("Snoring,", substring = true)
            compose.onNode(hasScrollToIndexAction()).performScrollToNode(row)
            compose.onNode(row).performClick()
            compose.onNodeWithText("Snoring Player").assertIsDisplayed()
            compose.onNodeWithText("Audio Unavailable").assertIsDisplayed()

            compose.onNodeWithContentDescription("Close").performClick()
            compose.waitForIdle()
            compose.onNodeWithText("Snoring Player").assertDoesNotExist()
            compose.onNode(row).assertIsDisplayed()
        }
    }

    @Test
    fun `a past night opens the morning briefing over the tabs, and closing it marks it shown`() {
        val graph = ApplicationProvider.getApplicationContext<TestApplication>().graph
        runBlocking { graph.commitNight(Sample.night(hours = 8.0)) }
        ActivityScenario.launch(MainActivity::class.java).use {
            // What it says depends on the day it runs; its Close button is the sheet's alone.
            compose.onNodeWithText("Close").performScrollTo().assertIsDisplayed().performClick()
            compose.waitForIdle()
            compose.onNodeWithText("Close").assertDoesNotExist()
        }
        assertNotNull(runBlocking { graph.infrastructure.preferences.observe().first() }.lastBriefingShown)
    }

    @Test
    fun `a night under way replaces the tabs, and a link waits until it is over`() {
        val activity = Robolectric.buildActivity(MainActivity::class.java).setup()
        val recorder = ApplicationProvider.getApplicationContext<TestApplication>().graph.nightRecorder
        recorder.recovered(Sample.night(hours = 7.5))
        compose.onNodeWithText("You slept 7h 30 mins").assertIsDisplayed()

        // A link arriving while the app runs, as Android delivers it to a singleTop Activity.
        activity.newIntent(link("last7nights"))
        compose.waitForIdle()
        compose.onNodeWithText("You slept 7h 30 mins").assertIsDisplayed()

        recorder.finish()
        title("Last 7 Nights").assertIsDisplayed()
        activity.pause().stop().destroy()
    }

    @Test
    fun `Android hands every link the app parses to this Activity`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        for (path in listOf("night/some-id", "last7nights", "start")) {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse("${BuildConfig.DEEP_LINK_SCHEME}://$path"))
                .setPackage(context.packageName)
            val handlers = context.packageManager.queryIntentActivities(intent, 0)
            assertEquals(MainActivity::class.java.name, handlers.singleOrNull()?.activityInfo?.name, path)
        }
    }

    @Test
    fun `a first launch shows onboarding, and Start Recording finishes it on the prestart`() {
        val preferences = ApplicationProvider.getApplicationContext<TestApplication>().graph.infrastructure.preferences
        (preferences as FakePreferencesStore).current.value = SleepPreferences(hasCompletedOnboarding = false)
        ActivityScenario.launch<MainActivity>(link("last7nights")).use {
            compose.onNodeWithText("Skip").performClick()
            // On a short screen the page scrolls to its buttons.
            compose.onNodeWithText("Start Recording").performScrollTo().performClick()

            title("Ready to track your sleep?").assertIsDisplayed()
            assertTrue(preferences.current.value.hasCompletedOnboarding)
        }
    }

    @Test
    fun `a link waits for onboarding, and Just browsing opens it`() {
        val preferences = ApplicationProvider.getApplicationContext<TestApplication>().graph.infrastructure.preferences
        (preferences as FakePreferencesStore).current.value = SleepPreferences(hasCompletedOnboarding = false)
        ActivityScenario.launch<MainActivity>(link("last7nights")).use {
            tab("Statistics").assertDoesNotExist()
            compose.onNodeWithText("Skip").performClick()
            compose.onNodeWithText("Just browsing (for now)").performScrollTo().performClick()

            tab("Statistics").assertIsSelected()
            title("Last 7 Nights").assertIsDisplayed()
        }
    }

    @Test
    fun `Back in onboarding goes a page back, then leaves`() {
        val preferences = ApplicationProvider.getApplicationContext<TestApplication>().graph.infrastructure.preferences
        (preferences as FakePreferencesStore).current.value = SleepPreferences(hasCompletedOnboarding = false)
        ActivityScenario.launch<MainActivity>(MainActivity::class.java).use { scenario ->
            compose.onNodeWithText("Let's do this").performScrollTo().performClick()
            compose.onNodeWithText("Cool, what else?").assertExists()

            scenario.onActivity { it.onBackPressedDispatcher.onBackPressed() }
            compose.onNodeWithText("Let's do this").assertExists()

            scenario.onActivity { it.onBackPressedDispatcher.onBackPressed() }
            scenario.onActivity { assertTrue(it.isFinishing) }
        }
    }
}
