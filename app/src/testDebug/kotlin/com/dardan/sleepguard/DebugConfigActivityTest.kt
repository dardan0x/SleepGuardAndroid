package com.dardan.sleepguard

import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.junit4.v2.createEmptyComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import com.dardan.sleepguard.core.domain.config.UpdateGate
import com.dardan.sleepguard.core.testing.FakeConfigOverrideStore
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Debug builds: Settings opens Debug Config, whose overrides change the app at once. */
@RunWith(RobolectricTestRunner::class)
@Config(application = TestApplication::class)
class DebugConfigActivityTest {
    @get:Rule
    val compose = createEmptyComposeRule()

    private val graph = ApplicationProvider.getApplicationContext<TestApplication>().graph
    private val overrides = graph.infrastructure.configOverrides as FakeConfigOverrideStore

    private fun tab(label: String): SemanticsNodeInteraction = compose.onNode(hasText(label) and isSelectable())

    private fun openDebugConfig() {
        tab("Settings").performClick()
        compose.onNodeWithText("Debug Config").performScrollTo().performClick()
    }

    @Test
    fun `a tab hidden in Debug Config leaves the bar`() {
        ActivityScenario.launch(MainActivity::class.java).use {
            openDebugConfig()
            compose.onNode(hasText("SESSIONS") and isToggleable()).performScrollTo().performClick()

            tab("Sessions").assertDoesNotExist()
            assertEquals(false, overrides.current.value.tabs?.first { it.tab.name == "SESSIONS" }?.isVisible)
        }
    }

    @Test
    fun `Mock Hard Update shows the required update`() {
        ActivityScenario.launch(MainActivity::class.java).use {
            openDebugConfig()
            compose.onNodeWithText("Mock Hard Update").performScrollTo().performClick()

            compose.onNodeWithText("Update Required").assertIsDisplayed()
            assertEquals(UpdateGate("99.0.0", "99.0.0"), overrides.current.value.updateGate)
        }
    }

    @Test
    fun `the graph builds Debug Config's ViewModel`() {
        assertNotNull(DebugConfig.newViewModel(graph, overrides))
    }
}
