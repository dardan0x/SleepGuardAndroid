package com.dardan.sleepguard.feature.statistics

import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.text.TextLayoutResult
import com.dardan.sleepguard.core.designsystem.SleepGuardPalette
import com.dardan.sleepguard.core.designsystem.SleepGuardTheme
import com.dardan.sleepguard.core.domain.rules.CalendarMonth
import com.dardan.sleepguard.core.domain.rules.NightDashboard
import com.dardan.sleepguard.core.domain.rules.NightDay
import com.dardan.sleepguard.feature.statistics.ScreenSamples.night
import com.dardan.sleepguard.feature.statistics.ScreenSamples.now
import com.dardan.sleepguard.feature.statistics.ScreenSamples.zone
import java.time.LocalDate
import java.time.YearMonth
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** The largest text size on the smallest phone: rows of fixed slots keep their labels whole. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "en-rUS-w360dp-h640dp")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class LargeTextLayoutTest {
    @get:Rule
    val compose = createComposeRule()

    @Before
    fun largestText() = RuntimeEnvironment.setFontScale(2f)

    @Test
    fun `every day of the week strip keeps its weekday on one line`() {
        val dashboard = checkNotNull(NightDashboard.make(listOf(night(1)), now, zone))
        val state = StatisticsUiState.Loaded(
            dashboard,
            dashboard.week(now, zone),
            NightDay.days(dashboard.recent, zone),
            zone
        )
        compose.setContent {
            SleepGuardTheme(SleepGuardPalette) { StatisticsScreen(state, StatisticsActions({}, {}, {}, {}, {}, {})) }
        }

        val heights = listOf("Monday, November 30", "Wednesday, December 2, Quiet", "Thursday, December 3")
            .map { compose.onNodeWithContentDescription(it).getUnclippedBoundsInRoot().let { b -> b.bottom - b.top } }
        assertEquals(1, heights.distinct().size, "$heights")
    }

    @Test
    fun `the month's three counts keep their labels whole`() {
        val nights = listOf(night(1))
        val selected = LocalDate.of(2026, 12, 2)
        compose.setContent {
            SleepGuardTheme(SleepGuardPalette) {
                CalendarScreen(
                    CalendarUiState.Loaded(
                        CalendarMonth.of(YearMonth.of(2026, 12), nights, zone),
                        selected,
                        CalendarMonth.nightOn(selected, nights, zone),
                        nights,
                        zone
                    ),
                    CalendarActions({}, {}, {}, {}, {}, {})
                )
            }
        }

        listOf("SESSIONS", "AVG SCORE", "LOUD NIGHTS").forEach {
            val label = compose.onNodeWithText(it, useUnmergedTree = true).performScrollTo()
            assertFalse(label.overflows(), it)
        }
    }

    private fun SemanticsNodeInteraction.overflows(): Boolean {
        val layout = mutableListOf<TextLayoutResult>()
        val measured = fetchSemanticsNode().config[SemanticsActions.GetTextLayoutResult].action?.invoke(layout)
        check(measured == true)
        return layout.single().hasVisualOverflow
    }
}
