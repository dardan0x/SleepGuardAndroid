package com.dardan.sleepguard.feature.recording

import androidx.compose.runtime.Composable
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.dardan.sleepguard.core.designsystem.SleepGuardPalette
import com.dardan.sleepguard.core.designsystem.SleepGuardTheme
import com.dardan.sleepguard.core.domain.detection.DetectionState
import com.dardan.sleepguard.core.domain.interrupter.Melody
import com.dardan.sleepguard.core.domain.interrupter.SnoreInterrupterMode
import com.dardan.sleepguard.core.domain.recording.InterrupterStatus
import com.dardan.sleepguard.core.testing.Sample
import java.time.ZoneOffset
import kotlin.test.assertEquals
import kotlin.time.Duration.Companion.minutes
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** The Snore Interrupter's row, sheet, sound picker and bedside controls. */
@RunWith(RobolectricTestRunner::class)
class InterrupterScreensTest {
    @get:Rule
    val compose = createComposeRule()

    private val calls = mutableListOf<String>()
    private val actions = InterrupterActions(
        onOpen = { calls += "open" },
        onModeSelected = { calls += "mode $it" },
        onSound = { calls += "sound" },
        onMelodySelected = { calls += "melody $it" },
        onSoundDone = { calls += "done" },
        onSave = { calls += "save" },
        onCancel = { calls += "cancel" },
        onRecord = { calls += "record" },
        onDelete = { calls += "delete ${it.id}" },
        recordPage = {}
    )
    private val mine = Melody(100, "custom_100.m4a", customName = "Snore stopper")

    private fun show(content: @Composable () -> Unit) = compose.setContent {
        SleepGuardTheme(SleepGuardPalette) { content() }
    }

    @Test
    fun `the row shows the mode and opens the sheet`() {
        show { InterrupterRow(SnoreInterrupterMode.THIRTY_SECONDS, actions.onOpen) }
        compose.onNodeWithText("30 seconds").assertExists()
        compose.onNodeWithText("Snore Interrupter").performClick()
        assertEquals(listOf("open"), calls)
    }

    @Test
    fun `the sheet shows the mode and the sound, and sends each choice`() {
        show {
            InterrupterSettings(InterrupterDraft(SnoreInterrupterMode.FIVE_SECONDS, melodyId = 7), emptyList(), actions)
        }
        compose.onNodeWithText("5 seconds").assertIsSelected()
        compose.onNodeWithText("Sound enabled").performScrollTo().assertExists()
        compose.onNodeWithText("Always").performScrollTo().performClick()
        compose.onNodeWithText("Baby Stop - Female Voice").performScrollTo().performClick()
        compose.onNodeWithText("SAVE").performClick()
        compose.onNodeWithText("Cancel").performClick()
        assertEquals(listOf("mode ALWAYS", "sound", "save", "cancel"), calls)
    }

    @Test
    fun `off, the sheet says the sound is disabled`() {
        show {
            InterrupterSettings(InterrupterDraft(SnoreInterrupterMode.NEVER, Melody.DEFAULT_ID), emptyList(), actions)
        }
        compose.onNodeWithText("Sound disabled").performScrollTo().assertExists()
    }

    @Test
    fun `the picker marks the chosen and the playing melody, and sends taps and Back`() {
        show {
            MelodyPicker(
                InterrupterDraft(SnoreInterrupterMode.ALWAYS, 2, choosingSound = true, previewingId = 2),
                emptyList(),
                actions
            )
        }
        compose.onNodeWithText("Clapping").assertIsSelected()
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, "Playing"))
        compose.onNodeWithText("Funny Cartoon").performScrollTo().performClick()
        compose.onNodeWithContentDescription("Back").performClick()
        assertEquals(listOf("melody 11", "done"), calls)
        compose.onNodeWithContentDescription("Delete").assertDoesNotExist()
    }

    @Test
    fun `the picker offers Record first, then one's own recordings with Delete`() {
        show {
            MelodyPicker(
                InterrupterDraft(SnoreInterrupterMode.ALWAYS, 100, choosingSound = true),
                listOf(mine),
                actions
            )
        }
        compose.onNodeWithText("Snore stopper").assertIsSelected()
        compose.onNodeWithText("Record yours").performClick()
        compose.onNodeWithText("Snore stopper").performClick()
        compose.onNodeWithContentDescription("Delete").performClick()
        assertEquals(listOf("record", "melody 100", "delete 100"), calls)
    }

    @Test
    fun `the sheet names one's own recording when it is the sound`() {
        show { InterrupterSettings(InterrupterDraft(SnoreInterrupterMode.ALWAYS, 100), listOf(mine), actions) }
        compose.onNodeWithText("Snore stopper").performScrollTo().assertExists()
    }

    private fun bedside(interrupter: InterrupterStatus) = show {
        BedsideClockScreen(
            BedsideUiState(
                time = Sample.start,
                elapsed = 10.minutes,
                eventCount = 0,
                db = -50f,
                snoreState = DetectionState.NONE,
                canStop = true,
                interrupter = interrupter
            ),
            BedsideActions({}, {}, {}, {}, { calls += "stop melody" }, { calls += "mute" }),
            minimumMinutes = 30,
            zone = ZoneOffset.UTC
        )
    }

    @Test
    fun `while it may play, the bedside clock says so and offers Mute`() {
        bedside(InterrupterStatus())
        compose.onNodeWithText("Snore Interrupter is enabled").assertExists()
        compose.onNodeWithText("Mute for session").performClick()
        assertEquals(listOf("mute"), calls)
    }

    @Test
    fun `while it plays, the bedside clock names it and offers Stop`() {
        bedside(InterrupterStatus(playing = Melody.resolve(6, emptyList())))
        compose.onNodeWithText("Playing: Attention Chime").assertExists()
        compose.onNodeWithText("Stop").performClick()
        assertEquals(listOf("stop melody"), calls)
    }

    @Test
    fun `muted, the bedside clock shows nothing of it`() {
        bedside(InterrupterStatus(muted = true))
        compose.onNodeWithText("Snore Interrupter is enabled").assertDoesNotExist()
        compose.onNodeWithText("Mute for session").assertDoesNotExist()
    }

    @Test
    fun `while one's own recording plays, the bedside clock names it`() {
        bedside(InterrupterStatus(playing = mine))
        compose.onNodeWithText("Playing: Snore stopper").assertExists()
    }
}
