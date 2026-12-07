package com.dardan.sleepguard.feature.debugconfig

import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isHeading
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextReplacement
import com.dardan.sleepguard.core.designsystem.SleepGuardPalette
import com.dardan.sleepguard.core.designsystem.SleepGuardTheme
import com.dardan.sleepguard.core.domain.config.AppTab
import com.dardan.sleepguard.core.domain.config.FeatureFlag
import com.dardan.sleepguard.core.domain.config.LearnTab
import com.dardan.sleepguard.core.domain.config.TabSetting
import com.dardan.sleepguard.core.domain.config.UpdateGate
import kotlin.test.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class DebugConfigScreenTest {
    @get:Rule
    val compose = createComposeRule()

    private val calls = mutableListOf<String>()

    private val actions = DebugConfigActions(
        onFlagChanged = { flag, on -> calls += "flag ${flag.key} $on" },
        onTabVisibleChanged = { tab, on -> calls += "tab $tab $on" },
        onTabOrderChanged = { tab, order -> calls += "order $tab $order" },
        onLearnChanged = { calls += "learn $it" },
        onMockRecommendedUpdate = { calls += "soft" },
        onMockRequiredUpdate = { calls += "hard" },
        onClearUpdateGate = { calls += "clear" },
        onResetAll = { calls += "reset" },
        onRetry = { calls += "retry" }
    )

    private val loaded = DebugConfigUiState.Loaded(
        flags = FeatureFlag.entries.map { it to true },
        tabs = listOf(TabSetting(AppTab.STATISTICS, true, 0), TabSetting(AppTab.SESSIONS, true, 1)),
        learn = LearnTab(isVisible = true, url = null),
        updateGate = UpdateGate("0.0.0", "99.0.0"),
        hasOverrides = false
    )

    private fun show(state: DebugConfigUiState) = compose.setContent {
        SleepGuardTheme(SleepGuardPalette) { DebugConfigScreen(state, "0.1.0", actions) }
    }

    @Test
    fun `flags and tabs toggle, and a tab's order steps`() {
        show(loaded)
        compose.onNode(hasText("Debug Config") and isHeading()).assertExists()

        compose.onNode(hasText("trends") and isToggleable()).performScrollTo().performClick()
        compose.onNode(hasText("SESSIONS") and isToggleable()).performScrollTo().performClick()

        assertEquals(listOf("flag trends false", "tab SESSIONS false"), calls)
    }

    @Test
    fun `Learn's page is applied, and the update gate buttons call theirs`() {
        show(loaded)
        compose.onNodeWithText("URL").performScrollTo().performTextReplacement("https://example.com/new")
        compose.onNodeWithText("Apply").performClick()
        compose.onNodeWithText("This build is 0.1.0. Minimum 0.0.0, recommended 99.0.0.", substring = true)
            .performScrollTo()
        compose.onNodeWithText("Mock Soft Update").performScrollTo().performClick()
        compose.onNodeWithText("Mock Hard Update").performScrollTo().performClick()
        compose.onNodeWithText("Clear Update Gate").performScrollTo().performClick()

        assertEquals(
            listOf("learn ${LearnTab(true, "https://example.com/new")}", "soft", "hard", "clear"),
            calls
        )
    }

    @Test
    fun `Reset All waits for an override`() {
        show(loaded)
        compose.onNodeWithText("Reset All Overrides").performScrollTo().assertIsNotEnabled()
    }

    @Test
    fun `the order steppers are labelled`() {
        show(loaded.copy(tabs = loaded.tabs.take(1)))
        compose.onAllNodesWithContentDescription("Order up")[0].performScrollTo().performClick()
        assertEquals(listOf("order STATISTICS 1"), calls)
    }

    @Test
    fun `an error offers Try Again`() {
        show(DebugConfigUiState.Error)
        compose.onNodeWithText("Try Again").performClick()
        assertEquals(listOf("retry"), calls)
    }
}
