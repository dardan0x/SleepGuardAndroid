package com.dardan.sleepguard.feature.nightdetail

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasScrollToIndexAction
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import com.dardan.sleepguard.core.designsystem.SleepGuardPalette
import com.dardan.sleepguard.core.designsystem.SleepGuardTheme
import com.dardan.sleepguard.core.domain.model.NightId
import com.dardan.sleepguard.core.domain.model.NightSummary
import com.dardan.sleepguard.core.domain.model.SleepStage
import com.dardan.sleepguard.core.domain.model.SleepStageSegment
import com.dardan.sleepguard.core.domain.rules.EventFilter
import com.dardan.sleepguard.core.domain.rules.SleepScoreConfig
import java.time.Instant
import java.time.ZoneOffset
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class SleepStagesScreenTest {
    @get:Rule
    val compose = createComposeRule()

    private val start = Instant.parse("2026-12-02T23:00:00Z")

    /** 2 h deep, then 6 h light: deep 25 %, light 75 %. */
    private val card = sleepStagesCard(
        listOf(
            SleepStageSegment(SleepStage.DEEP, 0.hours, 2.hours),
            SleepStageSegment(SleepStage.LIGHT, 2.hours, 6.hours)
        ),
        start,
        8.hours,
        SleepScoreConfig.Default
    )
    private val loaded = NightDetailUiState.Loaded(
        summary = NightSummary(NightId("n"), start, start.plusSeconds(8 * 3600), 81, 42.minutes, 0),
        duration = 8.hours,
        disturbances = 0,
        filters = emptyList(),
        filter = EventFilter.ALL,
        rows = emptyList(),
        stages = card
    )
    private val chart = hasContentDescription("Sleep stages").and(
        SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, "Deep 25%, REM 0%, Light 75%, Awake 0%")
    )

    private fun show(state: NightDetailUiState.Loaded) = compose.setContent {
        SleepGuardTheme(SleepGuardPalette) {
            NightDetailScreen(state, onBack = {}, onRetry = {}, onFilterSelected = {}, zone = ZoneOffset.UTC)
        }
    }

    /** A lazy list composes only what is on screen; on a small screen the card starts below it. */
    private fun scrollTo(node: SemanticsMatcher) = compose.onNode(hasScrollToIndexAction()).performScrollToNode(node)

    @Test
    fun `a night without stages has no stages card`() {
        show(loaded.copy(stages = null))

        compose.onNodeWithText("SLEEP STAGES").assertDoesNotExist()
    }

    @Test
    fun `the card shows the chart as one labelled node, and the legend's times`() {
        show(loaded)

        scrollTo(chart)
        compose.onNodeWithText("SLEEP STAGES").assertIsDisplayed()
        compose.onNode(chart).assertIsDisplayed()
        compose.onNodeWithText("Deep Sleep: 2h 0 mins").assertExists()
        compose.onNodeWithText("Light Sleep: 6h 0 mins").assertExists()
    }

    @Test
    fun `the chevron collapses and expands the chart`() {
        show(loaded)

        scrollTo(chart)
        compose.onNodeWithContentDescription("Collapse").performClick()
        compose.onNode(chart).assertDoesNotExist()

        compose.onNodeWithContentDescription("Expand").performClick()
        scrollTo(chart)
        compose.onNode(chart).assertIsDisplayed()
    }

    @Test
    fun `the info button opens the stages sheet, and close closes it`() {
        show(loaded)

        compose.onNodeWithContentDescription("About Sleep Stages").performClick()
        compose.onNodeWithText("Your Stages").assertExists()
        compose.onNodeWithText("Score Impact").assertExists()

        compose.onNodeWithContentDescription("Close").performClick()
        compose.waitForIdle()
        compose.onNodeWithText("Your Stages").assertDoesNotExist()
    }

    @Test
    fun `the sheet shows each stage's status, the recommendation when off target, and the penalty`() {
        compose.setContent {
            SleepGuardTheme(SleepGuardPalette) { card?.let { SleepStagesSheetContent(it, onClose = {}) } }
        }

        // Deep 25 % is good; REM 0 % is low; light 75 % is high; awake 0 % is good.
        compose.onNodeWithText("25% · 2h 0 mins").assertExists()
        compose.onNodeWithText("Recommended: ≥ 18%").assertExists()
        compose.onNodeWithText("Recommended: 45–55%").assertExists()
        compose.onNodeWithText("Recommended: ≥ 15%").assertDoesNotExist()
        // REM: (18 - 0) * 0.4 = 7.2, so 7 points.
        compose.onNodeWithText("This session's stage penalty: -7 points").assertExists()
    }
}
