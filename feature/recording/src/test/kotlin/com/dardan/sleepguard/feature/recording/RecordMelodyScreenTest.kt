package com.dardan.sleepguard.feature.recording

import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.dardan.sleepguard.core.designsystem.SleepGuardPalette
import com.dardan.sleepguard.core.designsystem.SleepGuardTheme
import kotlin.test.assertEquals
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** The Record page: the time, Record and Stop, then Play, SAVE and Re-record. */
@RunWith(RobolectricTestRunner::class)
class RecordMelodyScreenTest {
    @get:Rule
    val compose = createComposeRule()

    private val calls = mutableListOf<String>()

    private fun show(state: RecordMelodyUiState) = compose.setContent {
        SleepGuardTheme(SleepGuardPalette) {
            RecordMelodyScreen(
                state,
                RecordMelodyActions(
                    onRecordToggle = { calls += "record" },
                    onPlayToggle = { calls += "play" },
                    onSave = { calls += "save" },
                    onReRecord = { calls += "again" },
                    onBack = { calls += "back" }
                )
            )
        }
    }

    @Test
    fun `idle, it offers Record, off without the microphone`() {
        show(RecordMelodyUiState())
        compose.onNodeWithText("0.0").assertExists()
        compose.onNodeWithContentDescription("Record sound").assertIsNotEnabled()
        compose.onNodeWithText("SAVE").assertDoesNotExist()
    }

    @Test
    fun `recording, it shows the time and offers Stop`() {
        show(RecordMelodyUiState(RecordPhase.RECORDING, length = 4.7.seconds, canRecord = true))
        compose.onNodeWithText("4.7").assertExists()
        compose.onNodeWithContentDescription("Stop").performClick()
        assertEquals(listOf("record"), calls)
    }

    @Test
    fun `with a take, it offers Play, SAVE, Re-record and Back`() {
        show(RecordMelodyUiState(RecordPhase.RECORDED, length = 10.seconds, canRecord = true))
        compose.onNodeWithText("Play").performClick()
        compose.onNodeWithText("SAVE").performClick()
        compose.onNodeWithText("Re-record").performClick()
        compose.onNodeWithContentDescription("Back").performClick()
        assertEquals(listOf("play", "save", "again", "back"), calls)
    }

    @Test
    fun `a problem is said`() {
        show(RecordMelodyUiState(RecordPhase.RECORDED, canRecord = true, problem = RecordProblem.NOT_SAVED))
        compose.onNodeWithText("The sound couldn't be saved. Try again.").assertExists()
    }

    @Test
    fun `the time is seconds and tenths, rounded down`() {
        assertEquals("0.0", takeTime(0.milliseconds))
        assertEquals("4.7", takeTime(4_790.milliseconds))
        assertEquals("10.0", takeTime(10.seconds))
    }
}
