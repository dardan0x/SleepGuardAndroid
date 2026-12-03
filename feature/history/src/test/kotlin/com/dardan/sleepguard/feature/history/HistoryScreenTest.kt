package com.dardan.sleepguard.feature.history

import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import com.dardan.sleepguard.core.designsystem.SleepGuardPalette
import com.dardan.sleepguard.core.designsystem.SleepGuardTheme
import com.dardan.sleepguard.core.domain.model.NightId
import com.dardan.sleepguard.core.domain.model.NightSummary
import java.time.Instant
import java.time.ZoneOffset
import kotlin.test.assertEquals
import kotlin.time.Duration.Companion.minutes
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class HistoryScreenTest {
    @get:Rule
    val compose = createComposeRule()

    private val night = NightSummary(
        NightId("n"),
        Instant.parse("2026-12-02T22:40:00Z"),
        Instant.parse("2026-12-03T06:52:00Z"),
        score = 84,
        snoringDuration = 22.minutes,
        eventCount = 5
    )
    private val opened = mutableListOf<NightId>()
    private val asked = mutableListOf<NightSummary>()
    private val confirmed = mutableListOf<NightSummary>()
    private var dismissed = 0
    private val actions = HistoryActions({ opened += it }, { asked += it }, { confirmed += it }, { dismissed++ })

    private fun show(state: HistoryUiState) = compose.setContent {
        SleepGuardTheme(SleepGuardPalette) { HistoryScreen(state, actions, ZoneOffset.UTC) }
    }

    private val deleteAction = SemanticsMatcher("has the Delete action") { node ->
        node.config.getOrElseNullable(SemanticsActions.CustomActions) { null }.orEmpty().any { it.label == "Delete" }
    }

    @Test
    fun `the empty state says how nights arrive`() {
        show(HistoryUiState(HistoryUiState.Content.Empty))

        compose.onNodeWithText("No recordings yet").assertIsDisplayed()
    }

    @Test
    fun `a night shows its date, length, events and score, and opens on tap`() {
        show(HistoryUiState(HistoryUiState.Content.Loaded(listOf(night))))

        compose.onNodeWithText("DECEMBER 2026").assertIsDisplayed()
        compose.onNodeWithText("Dec 2, 2026", substring = true).assertIsDisplayed()
        compose.onNodeWithText("8h 12 mins • 5 events", substring = true).assertIsDisplayed()
        compose.onNode(
            SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, "84 out of 100"),
            useUnmergedTree = true
        )
            .assertExists()

        compose.onNode(deleteAction).performClick()
        assertEquals(listOf(night.id), opened)
    }

    @Test
    fun `a long press, or the accessibility action, asks to delete`() {
        show(HistoryUiState(HistoryUiState.Content.Loaded(listOf(night))))

        compose.onNode(deleteAction).performTouchInput { longClick() }
        compose.onNode(deleteAction).assertExists()

        assertEquals(listOf(night), asked)
    }

    @Test
    fun `the confirmation deletes or cancels`() {
        show(HistoryUiState(HistoryUiState.Content.Loaded(listOf(night)), HistoryAlert.ConfirmDelete(night)))

        compose.onNodeWithText("Delete This Night?").assertIsDisplayed()
        compose.onNodeWithText("Cancel").performClick()
        compose.onNodeWithText("Delete").performClick()

        assertEquals(1, dismissed)
        assertEquals(listOf(night), confirmed)
    }

    @Test
    fun `a failed delete is explained`() {
        show(HistoryUiState(HistoryUiState.Content.Loaded(listOf(night)), HistoryAlert.DeleteFailed))

        compose.onNodeWithText("Couldn't Delete Night").assertIsDisplayed()
        compose.onNodeWithText("OK").performClick()

        assertEquals(1, dismissed)
    }
}
