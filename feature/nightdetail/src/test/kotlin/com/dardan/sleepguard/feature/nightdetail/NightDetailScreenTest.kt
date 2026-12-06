package com.dardan.sleepguard.feature.nightdetail

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasScrollToIndexAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import com.dardan.sleepguard.core.designsystem.SleepGuardPalette
import com.dardan.sleepguard.core.designsystem.SleepGuardTheme
import com.dardan.sleepguard.core.domain.model.NightEventId
import com.dardan.sleepguard.core.domain.model.NightId
import com.dardan.sleepguard.core.domain.model.NightSummary
import com.dardan.sleepguard.core.domain.model.SnoreIntensity
import com.dardan.sleepguard.core.domain.model.SoundCategory
import com.dardan.sleepguard.core.domain.rules.EventFilter
import com.dardan.sleepguard.core.domain.rules.EventListRow
import java.time.Instant
import java.time.ZoneOffset
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
class NightDetailScreenTest {
    @get:Rule
    val compose = createComposeRule()

    private val start = Instant.parse("2026-12-02T23:00:00Z")
    private val loaded = NightDetailUiState.Loaded(
        summary = NightSummary(NightId("n"), start, start.plusSeconds(8 * 3600), 81, 42.minutes, 6),
        duration = 8.hours,
        disturbances = 1,
        filters = EventFilter.entries,
        filter = EventFilter.ALL,
        rows = listOf(
            EventListRow(
                NightEventId("a"),
                start.plusSeconds(1800),
                150.seconds,
                SoundCategory.SNORING,
                SnoreIntensity.LOUD
            )
        )
    )
    private var backs = 0
    private var retries = 0
    private val filters = mutableListOf<EventFilter>()
    private val played = mutableListOf<NightEventId>()
    private val calls = mutableListOf<String>()

    private fun show(state: NightDetailUiState) = compose.setContent {
        SleepGuardTheme(SleepGuardPalette) {
            NightDetailScreen(
                state,
                { backs++ },
                { retries++ },
                { filters += it },
                { played += it },
                ZoneOffset.UTC,
                onExportReport = { calls += "report" },
                onShareClip = { calls += "share ${it.value}" },
                onAlertDismissed = { calls += "dismiss" }
            )
        }
    }

    @Test
    fun `a loaded night shows its score, stats and events`() {
        show(loaded)

        compose.onNode(
            SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, "81 out of 100")
        ).assertExists()
        compose.onNodeWithText("8:00:00").assertIsDisplayed()
        // A lazy list composes only what is on screen: scroll to the events first.
        compose.onNode(hasScrollToIndexAction()).performScrollToNode(hasText("EVENTS · 1"))
        compose.onNodeWithText("EVENTS · 1").assertIsDisplayed()
        // Android 16 writes a narrow no-break space (U+202F) before AM and PM.
        val snoring = "Snoring, 11:30\u202FPM, 2:30"
        compose.onNode(hasScrollToIndexAction()).performScrollToNode(hasContentDescription(snoring))
        compose.onNodeWithContentDescription(snoring).assertIsDisplayed()
    }

    @Test
    @Config(qualifiers = "w411dp-h891dp")
    fun `on a phone the stats sit beside the score`() {
        show(loaded)
        assertTrue(stats().top < ring().bottom)
    }

    @Test
    @Config(qualifiers = "w411dp-h891dp")
    fun `with the largest text the stats move under the score rather than squeeze beside it`() {
        RuntimeEnvironment.setFontScale(2f)
        show(loaded)
        assertTrue(stats().top >= ring().bottom)
    }

    private fun ring() =
        compose.onNode(SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, "81 out of 100"))
            .getUnclippedBoundsInRoot()

    private fun stats() = compose.onNodeWithText("8:00:00", useUnmergedTree = true).getUnclippedBoundsInRoot()

    @Test
    fun `tapping an event plays it`() {
        show(loaded)
        val snoring = "Snoring, 11:30\u202FPM, 2:30"
        compose.onNode(hasScrollToIndexAction()).performScrollToNode(hasContentDescription(snoring))
        compose.onNodeWithContentDescription(snoring).performClick()

        assertEquals(listOf(NightEventId("a")), played)
    }

    @Test
    fun `choosing a filter asks for it`() {
        show(loaded)

        compose.onNode(hasScrollToIndexAction()).performScrollToNode(hasText("Sleep Talking"))
        compose.onNodeWithText("Sleep Talking").performClick()

        assertEquals(listOf(EventFilter.SLEEP_TALKING), filters)
    }

    @Test
    fun `an error offers to try again`() {
        show(NightDetailUiState.Error)

        compose.onNodeWithText("Unable to load session").assertIsDisplayed()
        compose.onNodeWithText("Try Again").performClick()

        assertEquals(1, retries)
    }

    @Test
    fun `a missing night says so, and back goes back`() {
        show(NightDetailUiState.NotFound)

        compose.onNodeWithText("Night not found").assertIsDisplayed()
        compose.onNodeWithText("Back").performClick()

        assertEquals(1, backs)
    }

    @Test
    fun `a loaded night offers Export PDF report`() {
        show(loaded)
        compose.onNodeWithContentDescription("Export PDF report").performClick()
        assertEquals(listOf("report"), calls)
    }

    @Test
    fun `while the report is made, the button shows it is generating`() {
        show(loaded.copy(isMakingReport = true))
        compose.onNodeWithContentDescription("Generating report").assertExists()
        compose.onNodeWithContentDescription("Export PDF report").assertDoesNotExist()
    }

    @Test
    fun `a row without a clip has no Share`() {
        show(loaded)
        val snoring = "Snoring, 11:30\u202FPM, 2:30"
        compose.onNode(hasScrollToIndexAction()).performScrollToNode(hasContentDescription(snoring))
        compose.onNodeWithContentDescription(snoring).assertIsDisplayed()
        compose.onNodeWithContentDescription("Share").assertDoesNotExist()
    }

    @Test
    fun `Share sends the row's clip`() {
        show(loaded.copy(clips = mapOf(NightEventId("a") to "a.m4a")))
        compose.onNode(hasScrollToIndexAction()).performScrollToNode(hasContentDescription("Share"))
        compose.onNodeWithContentDescription("Share").performClick()
        assertEquals(listOf("share a"), calls)
    }

    @Test
    fun `a report that failed says so, and OK dismisses it`() {
        show(loaded.copy(alert = NightDetailAlert.REPORT_FAILED))
        compose.onNodeWithText("Couldn't Create Report").assertExists()
        compose.onNodeWithText("OK").performClick()
        assertEquals(listOf("dismiss"), calls)
    }
}
