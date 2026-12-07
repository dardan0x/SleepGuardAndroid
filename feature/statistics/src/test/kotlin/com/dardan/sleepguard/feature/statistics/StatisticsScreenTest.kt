package com.dardan.sleepguard.feature.statistics

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.dardan.sleepguard.core.designsystem.SleepGuardPalette
import com.dardan.sleepguard.core.designsystem.SleepGuardTheme
import com.dardan.sleepguard.core.domain.rules.NightDashboard
import com.dardan.sleepguard.core.domain.rules.NightDay
import com.dardan.sleepguard.feature.statistics.ScreenSamples.night
import com.dardan.sleepguard.feature.statistics.ScreenSamples.now
import com.dardan.sleepguard.feature.statistics.ScreenSamples.zone
import kotlin.test.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "en-rUS")
class StatisticsScreenTest {
    @get:Rule
    val compose = createComposeRule()

    private val asked = mutableListOf<String>()
    private val actions =
        StatisticsActions(
            onShowTrends = { asked += "trends" },
            onShowCalendar = { asked += "calendar" },
            onShowLastSevenNights = { asked += "last7" },
            onStartRecording = { asked += "start" },
            onOpenProfile = { asked += "profile" },
            onProfilePromptDismissed = { asked += "dismiss" }
        )

    private fun show(state: StatisticsUiState) = compose.setContent {
        SleepGuardTheme(SleepGuardPalette) { StatisticsScreen(state, actions) }
    }

    private fun loaded(vararg daysAgo: Long): StatisticsUiState.Loaded {
        val dashboard = checkNotNull(NightDashboard.make(daysAgo.map { night(it) }, now, zone))
        return StatisticsUiState.Loaded(
            dashboard,
            dashboard.week(now, zone),
            NightDay.days(dashboard.recent, zone),
            zone
        )
    }

    @Test
    fun `the profile prompt opens the editor or is dismissed, and is absent when not due`() {
        show(loaded(1, 2, 3).copy(showsProfilePrompt = true))
        compose.onNodeWithText("Make this yours").assertIsDisplayed()
        compose.onNodeWithText("Set Up Profile").performClick()
        compose.onNodeWithContentDescription("Close").performClick()
        assertEquals(listOf("profile", "dismiss"), asked)
    }

    @Test
    fun `without the prompt due, there is no card`() {
        show(loaded(1, 2, 3))
        compose.onNodeWithText("Make this yours").assertDoesNotExist()
    }

    @Test
    fun `without nights it invites a first recording`() {
        show(StatisticsUiState.Empty)

        compose.onNodeWithText("No sessions yet").assertIsDisplayed()
        compose.onNodeWithText("Start Recording").performClick()
        assertEquals(listOf("start"), asked)
    }

    @Test
    fun `with nights, Start Recording stays in view below the dashboard`() {
        show(loaded(1, 2, 3))

        compose.onNodeWithText("See all").performScrollTo()
        compose.onNodeWithText("Start Recording").assertIsDisplayed().performClick()
        assertEquals(listOf("start"), asked)
    }

    @Test
    fun `the latest night reads as last night, with its date, times and stats`() {
        show(loaded(1, 3))

        compose.onNodeWithText("LAST NIGHT").assertIsDisplayed()
        // Android 16 writes a narrow no-break space (U+202F) before AM and PM.
        compose.onNodeWithText("Dec 2 · 11:10\u202FPM – 6:45\u202FAM").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("7:35:00").assertExists() // duration, in the stats grid
        compose.onNode(
            hasContentDescription("Sleep score") and
                SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, "84 out of 100")
        ).assertExists()
    }

    @Test
    fun `an older latest night reads as last time`() {
        show(loaded(3))

        compose.onNodeWithText("LAST TIME").assertIsDisplayed()
    }

    @Test
    fun `the week strip reads each day with its snoring level, and the chart each day's score`() {
        show(loaded(1))

        // 22 min of a 7 h 35 min night: under 5 %, quiet.
        compose.onNodeWithContentDescription("Wednesday, December 2, Quiet").assertExists()
        compose.onNodeWithContentDescription("Thursday, December 3").assertIsSelected() // today, no night
        compose.onNode(
            hasContentDescription("Wednesday") and
                SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, "84 out of 100")
        ).assertExists()
    }

    @Test
    fun `Calendar, View month and See all ask for their screens`() {
        show(loaded(1))

        compose.onNodeWithText("Calendar").performClick()
        compose.onNodeWithText("View month").performClick()
        compose.onNodeWithText("See all").performScrollTo().performClick()

        assertEquals(listOf("calendar", "trends", "last7"), asked)
    }
}
