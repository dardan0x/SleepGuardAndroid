package com.dardan.sleepguard.feature.statistics

import androidx.compose.runtime.Composable
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.dardan.sleepguard.core.designsystem.SleepGuardPalette
import com.dardan.sleepguard.core.designsystem.SleepGuardTheme
import com.dardan.sleepguard.core.domain.model.NightId
import com.dardan.sleepguard.core.domain.rules.CalendarMonth
import com.dardan.sleepguard.core.domain.rules.NightDay
import com.dardan.sleepguard.core.domain.rules.NightDayStats
import com.dardan.sleepguard.core.domain.rules.NightPeriod
import com.dardan.sleepguard.core.domain.rules.ScoreTrend
import com.dardan.sleepguard.feature.statistics.ScreenSamples.night
import com.dardan.sleepguard.feature.statistics.ScreenSamples.now
import com.dardan.sleepguard.feature.statistics.ScreenSamples.zone
import java.time.LocalDate
import java.time.YearMonth
import kotlin.test.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Trends, Calendar and Last 7 Nights, each from a fixed state (en-US). */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "en-rUS")
class StatisticsSubscreensTest {
    @get:Rule
    val compose = createComposeRule()

    private val events = mutableListOf<Any>()

    private fun show(content: @Composable () -> Unit) = compose.setContent {
        SleepGuardTheme(SleepGuardPalette, content)
    }

    @Test
    fun `Trends shows the period's numbers, switches range, and goes back`() {
        val nights = listOf(night(1, score = 90), night(2, score = 70))
        val period = NightPeriod.lastDays(TrendsRange.WEEK.days, nights, now, zone)
        show {
            TrendsScreen(
                TrendsUiState.Loaded(TrendsRange.WEEK, period, NightDay.days(period.nights, zone)),
                { events += it },
                { events += "back" }
            )
        }

        compose.onNodeWithText("Week").assertIsSelected()
        compose.onNodeWithText("80").assertExists() // average score
        compose.onNodeWithText("Month").performClick()
        compose.onNodeWithText("Back").performClick()

        assertEquals(listOf<Any>(TrendsRange.MONTH, "back"), events)
    }

    @Test
    fun `the calendar selects days, moves months, and opens the selected night`() {
        val nights = listOf(night(1), night(5, loudest = null))
        val selected = LocalDate.of(2026, 12, 2)
        val actions = CalendarActions(
            onPreviousMonth = { events += "previous" },
            onNextMonth = { events += "next" },
            onToday = { events += "today" },
            onDaySelected = { events += it },
            onOpenNight = { events += it },
            onBack = { events += "back" }
        )
        show {
            CalendarScreen(
                CalendarUiState.Loaded(
                    CalendarMonth.of(YearMonth.of(2026, 12), nights, zone),
                    selected,
                    CalendarMonth.nightOn(selected, nights, zone),
                    nights,
                    zone
                ),
                actions
            )
        }

        compose.onNodeWithText("December 2026").assertIsDisplayed()
        compose.onNodeWithContentDescription("Wednesday, December 2, Loud snoring").assertIsSelected()
        compose.onNodeWithContentDescription("Friday, December 18").performClick()
        compose.onNodeWithContentDescription("Previous month").performClick()
        compose.onNodeWithContentDescription("Next month").performClick()
        compose.onNodeWithText("Today").performClick()
        compose.onNodeWithText("Loud snoring · 84 out of 100").performScrollTo().performClick()

        assertEquals(
            listOf<Any>(LocalDate.of(2026, 12, 18), "previous", "next", "today", NightId("n1")),
            events
        )
    }

    @Test
    fun `Last 7 Nights shows the trend and opens a day's first night`() {
        val stats = NightDayStats.recent(listOf(night(1, score = 90), night(2, score = 70)), zone)
        show { LastSevenNightsScreen(LastSevenNightsUiState.Loaded(stats, ScoreTrend(5)), { events += it }, {}) }

        compose.onNodeWithText("80").assertIsDisplayed()
        compose.onNodeWithText("↗ +5 vs prev wk").assertIsDisplayed()
        compose.onNodeWithText("90 Wed", useUnmergedTree = true).assertExists() // best day
        compose.onNodeWithText("Tue").performScrollTo().performClick() // December 1

        assertEquals(listOf<Any>(NightId("n2")), events)
    }
}
