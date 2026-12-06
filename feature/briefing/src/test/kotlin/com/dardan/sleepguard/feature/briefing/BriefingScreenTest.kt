package com.dardan.sleepguard.feature.briefing

import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.dardan.sleepguard.core.designsystem.SleepGuardPalette
import com.dardan.sleepguard.core.designsystem.SleepGuardTheme
import com.dardan.sleepguard.core.domain.briefing.BriefingInsight
import com.dardan.sleepguard.core.domain.briefing.LifestyleChip
import kotlin.test.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class BriefingScreenTest {
    @get:Rule
    val compose = createComposeRule()

    private val calls = mutableListOf<String>()

    private fun show(state: BriefingUiState.Showing) = compose.setContent {
        SleepGuardTheme(SleepGuardPalette) { BriefingScreen(state, { calls += "chip $it" }, { calls += "close" }) }
    }

    @Test
    fun `every part of the briefing reads as iOS's text`() {
        show(BriefingUiState.Showing(sampleBriefing))
        compose.onNodeWithText("Good morning, Alex.").assertExists()
        compose.onNodeWithText("Last night you slept 7h 30m with 12 min of snoring. Score: 82.").assertExists()
        compose.onNodeWithText("12m").assertExists()
        compose.onNodeWithText(
            "Your score climbed to 82, up from a 70 recent average. " +
                "You're averaging about 7h 30m — about 30 min short of your 8h goal."
        ).assertExists()
        compose.onNodeWithText("Complete your profile for more personalized insights.").performScrollTo()
        compose.onNodeWithText("Sleep is the best meditation. Keep the momentum.").performScrollTo()
        compose.onNodeWithText("Nice jump tonight. What did you do differently?").performScrollTo()
    }

    @Test
    fun `an answer, Skip, Close and the close icon each send their intent`() {
        show(BriefingUiState.Showing(sampleBriefing))
        compose.onNodeWithText("Slept earlier").performScrollTo().performClick()
        compose.onNodeWithText("Skip").performScrollTo().performClick()
        compose.onNodeWithText("Close").performScrollTo().performClick()
        compose.onNodeWithContentDescription("Close").performScrollTo().performClick()
        assertEquals(listOf("chip ${LifestyleChip.SLEPT_EARLIER}", "close", "close", "close"), calls)
    }

    @Test
    fun `a score change of one point is singular`() {
        val briefing = sampleBriefing.copy(insight = listOf(BriefingInsight.WeeklyScoreUp(1)))
        show(BriefingUiState.Showing(briefing))
        compose.onNodeWithText("Score up 1 point from your weekly average.").assertExists()
    }

    @Test
    fun `an answer that wasn't kept is said, and OK closes`() {
        show(BriefingUiState.Showing(sampleBriefing.copy(survey = null), answerFailed = true))
        compose.onNodeWithText("Your answer couldn't be saved. The briefing will close.").assertExists()
        compose.onNodeWithText("OK").performClick()
        assertEquals(listOf("close"), calls)
    }
}
