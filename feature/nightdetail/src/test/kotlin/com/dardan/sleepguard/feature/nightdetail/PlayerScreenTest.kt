package com.dardan.sleepguard.feature.nightdetail

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.dardan.sleepguard.core.designsystem.SleepGuardPalette
import com.dardan.sleepguard.core.designsystem.SleepGuardTheme
import com.dardan.sleepguard.core.domain.model.NightEventId
import com.dardan.sleepguard.core.domain.model.SnoreIntensity
import com.dardan.sleepguard.core.domain.model.SoundCategory
import java.time.Instant
import kotlin.test.assertEquals
import kotlin.time.Duration.Companion.seconds
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class PlayerScreenTest {
    @get:Rule
    val compose = createComposeRule()

    private val start = Instant.parse("2026-12-02T23:00:00Z")
    private val clips = listOf(
        PlayerClip(NightEventId("a"), start, 20.seconds, SoundCategory.SNORING, SnoreIntensity.LIGHT),
        PlayerClip(NightEventId("b"), start.plusSeconds(100), 30.seconds, SoundCategory.SNORING, SnoreIntensity.LOUD)
    )
    private val asked = mutableListOf<String>()
    private val actions = PlayerActions(
        onToggle = { asked += "toggle" },
        onSkip = { asked += if (it) "forward" else "back" },
        onSelect = { asked += "select $it" },
        onEnhancedChange = { asked += "enhanced $it" },
        onClose = { asked += "close" }
    )

    private fun show(playback: PlayerUiState.Playback) = compose.setContent {
        SleepGuardTheme(SleepGuardPalette) {
            PlayerScreen(PlayerUiState.Loaded(SoundCategory.SNORING, clips, playback), actions)
        }
    }

    private val playing = PlayerUiState.Playback(
        index = 1,
        audio = PlayerUiState.Audio.READY,
        isPlaying = true,
        currentTime = 30.seconds,
        totalDuration = 50.seconds
    )

    @Test
    fun `the player names the kind, the event, and forwards its controls`() {
        show(playing)

        compose.onNodeWithText("Snoring Player").assertIsDisplayed()
        compose.onNodeWithText("Event 2 / 2").assertIsDisplayed()
        compose.onNodeWithContentDescription("Pause").performClick()
        compose.onNodeWithContentDescription("Back 15 seconds").performClick()
        compose.onNodeWithContentDescription("Forward 15 seconds").performClick()
        compose.onNodeWithText("Enhanced Audio").performScrollTo()
        compose.onNodeWithText("EVENTS").performScrollTo().assertIsDisplayed()
        compose.onNodeWithContentDescription("Close").performClick()

        assertEquals(listOf("toggle", "back", "forward", "close"), asked)
    }

    @Test
    fun `an event without audio says so`() {
        show(playing.copy(index = 0, audio = PlayerUiState.Audio.NONE, isPlaying = false))

        compose.onNodeWithText("Audio Unavailable").assertIsDisplayed()
    }

    @Test
    fun `while the clip opens, it says it is loading`() {
        show(playing.copy(audio = PlayerUiState.Audio.LOADING, isPlaying = false))

        compose.onNodeWithText("Loading audio…").assertIsDisplayed()
    }
}
