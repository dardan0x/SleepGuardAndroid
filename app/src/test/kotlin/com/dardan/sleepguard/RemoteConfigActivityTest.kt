package com.dardan.sleepguard

import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.junit4.v2.createEmptyComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import com.dardan.sleepguard.core.domain.config.AppConfig
import com.dardan.sleepguard.core.domain.config.AppTab
import com.dardan.sleepguard.core.domain.config.LearnTab
import com.dardan.sleepguard.core.domain.config.TabSetting
import com.dardan.sleepguard.core.domain.config.UpdateGate
import com.dardan.sleepguard.core.testing.FakeAppConfigSource
import com.dardan.sleepguard.core.testing.Sample
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

/** The tab bar and the Learn tab follow remote config (ADR 0017), on in-memory ports. */
@RunWith(RobolectricTestRunner::class)
@Config(application = TestApplication::class)
class RemoteConfigActivityTest {
    @get:Rule
    val compose = createEmptyComposeRule()

    private val graph = ApplicationProvider.getApplicationContext<TestApplication>().graph
    private val config = graph.infrastructure.config as FakeAppConfigSource

    private fun tab(label: String): SemanticsNodeInteraction = compose.onNode(hasText(label) and isSelectable())

    @Test
    fun `the app fetches remote config when it comes to the front`() {
        ActivityScenario.launch(MainActivity::class.java).use {
            compose.waitForIdle()
            assertTrue(config.refreshes >= 1)
        }
    }

    @Test
    fun `remote config hides the Learn tab and orders the bar`() {
        config.current.value = AppConfig.defaults(LearnTab(isVisible = false, url = null)).copy(
            tabs = listOf(
                TabSetting(AppTab.SETTINGS, isVisible = true, order = 0),
                TabSetting(AppTab.STATISTICS, isVisible = true, order = 1),
                TabSetting(AppTab.SESSIONS, isVisible = true, order = 2)
            )
        )
        ActivityScenario.launch(MainActivity::class.java).use {
            tab("Statistics").assertIsSelected()
            tab("Learn").assertDoesNotExist()
            assertTrue(
                tab("Settings").getUnclippedBoundsInRoot().left < tab("Statistics").getUnclippedBoundsInRoot().left
            )
        }
    }

    @Test
    fun `the Learn tab opens the page remote config names`() {
        config.current.value = AppConfig.defaults(LearnTab(isVisible = true, url = "https://example.com/learn"))
        ActivityScenario.launch(MainActivity::class.java).use {
            tab("Learn").performClick()
            compose.onNodeWithText("Open Learn").assertIsDisplayed()
        }
    }

    @Test
    fun `the Learn tab shows before Settings, and without a page has iOS's empty state`() {
        config.current.value = AppConfig.defaults(LearnTab(isVisible = true, url = null))
        ActivityScenario.launch(MainActivity::class.java).use {
            val learn = tab("Learn").getUnclippedBoundsInRoot().left
            assertTrue(tab("Sessions").getUnclippedBoundsInRoot().left < learn)
            assertTrue(learn < tab("Settings").getUnclippedBoundsInRoot().left)

            tab("Learn").performClick()
            compose.onNodeWithText("No content available.").assertIsDisplayed()
        }
    }

    @Test
    fun `a value that hides the tab showing moves to the first tab`() {
        config.current.value = AppConfig.defaults(LearnTab(isVisible = true, url = null))
        ActivityScenario.launch(MainActivity::class.java).use {
            tab("Learn").performClick()
            tab("Learn").assertIsSelected()

            config.current.value = AppConfig.defaults(learn = null)

            tab("Learn").assertDoesNotExist()
            tab("Statistics").assertIsSelected()
        }
    }

    private fun gate(minimum: String, recommended: String) {
        config.current.value = config.current.value.copy(updateGate = UpdateGate(minimum, recommended))
    }

    @Test
    fun `a required update covers the app, Update Now opens the store, and Back leaves`() {
        gate(minimum = "99.0.0", recommended = "99.0.0")
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            compose.onNodeWithText("Update Required").assertIsDisplayed()
            compose.onNodeWithText("Not Now").assertDoesNotExist()

            compose.onNodeWithText("Update Now").performClick()
            scenario.onActivity { activity ->
                val opened = assertNotNull(shadowOf(activity).nextStartedActivity)
                assertEquals("market://details?id=${activity.packageName}", opened.dataString)
            }

            scenario.onActivity { it.onBackPressedDispatcher.onBackPressed() }
            scenario.onActivity { assertTrue(it.isFinishing) }
        }
    }

    @Test
    fun `a recommended update can be put off, and stays off for that version`() {
        gate(minimum = "0.0.0", recommended = "99.0.0")
        ActivityScenario.launch(MainActivity::class.java).use {
            compose.onNodeWithText("Update Available").assertIsDisplayed()
            compose.onNodeWithText("Not Now").performClick()
            compose.onNodeWithText("Update Available").assertDoesNotExist()
            tab("Statistics").assertIsSelected()
        }
        assertEquals(
            "99.0.0",
            runBlocking {
                graph.infrastructure.preferences.observe().first()
            }.lastSoftUpdatePromptVersion
        )
    }

    @Test
    fun `the gate never covers a night under way, and shows when it is over`() {
        gate(minimum = "99.0.0", recommended = "99.0.0")
        val activity = Robolectric.buildActivity(MainActivity::class.java).setup()
        graph.nightRecorder.recovered(Sample.night(hours = 7.5))
        compose.onNodeWithText("You slept 7h 30 mins").assertIsDisplayed()
        compose.onNodeWithText("Update Required").assertDoesNotExist()

        graph.nightRecorder.finish()
        compose.onNodeWithText("Update Required").assertIsDisplayed()
        activity.pause().stop().destroy()
    }
}
