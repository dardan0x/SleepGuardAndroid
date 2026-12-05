package com.dardan.sleepguard.feature.recording

import com.dardan.sleepguard.core.domain.interrupter.InterrupterSounds
import com.dardan.sleepguard.core.domain.interrupter.Melody
import com.dardan.sleepguard.core.domain.recording.AudioCaptureException
import com.dardan.sleepguard.core.testing.FakeCustomMelodyStore
import com.dardan.sleepguard.core.testing.FakeMelodyPlayer
import com.dardan.sleepguard.core.testing.FakeMelodyRecorder
import com.dardan.sleepguard.core.testing.MainDispatcherRule
import java.io.IOException
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test

/** The Record page, on virtual time: a take grows a tenth of a second per tick, up to ten seconds. */
@OptIn(ExperimentalCoroutinesApi::class)
class RecordMelodyViewModelTest {
    @get:Rule
    val main = MainDispatcherRule(StandardTestDispatcher())

    private val recorder = FakeMelodyRecorder()
    private val player = FakeMelodyPlayer()
    private val recordings = FakeCustomMelodyStore(listOf(Melody(100, "custom_100.m4a", customName = "My Sound 1")))
    private val viewModel by lazy {
        RecordMelodyViewModel(InterrupterSounds({ player }, { recorder }, recordings))
    }
    private val state get() = viewModel.uiState.value

    @Test
    fun `Record stays off until the microphone may be used`() = runTest(main.dispatcher) {
        viewModel.onRecordToggle()
        runCurrent()
        assertEquals(RecordMelodyUiState(nameNumber = 2), state)
        assertEquals(0, recorder.takes)

        viewModel.onMicrophoneChecked(true)
        assertTrue(state.canRecord)
    }

    @Test
    fun `recording shows the take's length, and Stop leaves a take to hear`() = runTest(main.dispatcher) {
        viewModel.onMicrophoneChecked(true)
        viewModel.onRecordToggle()
        advanceTimeBy(4_700.milliseconds)
        runCurrent()
        assertEquals(RecordPhase.RECORDING, state.phase)
        assertEquals(4.7.seconds, state.length)

        viewModel.onRecordToggle()
        runCurrent()
        assertEquals(RecordPhase.RECORDED, state.phase)

        viewModel.onPlayToggle()
        runCurrent()
        assertTrue(state.isPlaying)
        assertEquals(listOf(FakeMelodyRecorder.TAKE.sound to false), player.starts)
        player.finish()
        runCurrent()
        assertFalse(state.isPlaying)
    }

    @Test
    fun `a take stops by itself at ten seconds`() = runTest(main.dispatcher) {
        viewModel.onMicrophoneChecked(true)
        viewModel.onRecordToggle()
        advanceUntilIdle()
        assertEquals(RecordPhase.RECORDED, state.phase)
        assertEquals(10.seconds, state.length)
    }

    @Test
    fun `SAVE keeps the take under its name, and the page closes`() = runTest(main.dispatcher) {
        viewModel.onMicrophoneChecked(true)
        viewModel.onRecordToggle()
        advanceUntilIdle()
        viewModel.onSave("My Sound 2")
        runCurrent()

        assertTrue(state.saved)
        assertEquals("My Sound 2", recordings.recordings.value.last().customName)
        assertEquals(listOf(FakeMelodyRecorder.TAKE), recordings.kept)
        assertEquals(3, state.nameNumber)
    }

    @Test
    fun `a take that can't be kept stays, to try again`() = runTest(main.dispatcher) {
        viewModel.onMicrophoneChecked(true)
        viewModel.onRecordToggle()
        advanceUntilIdle()
        recordings.failure = IOException("disk")
        viewModel.onSave("My Sound 2")
        runCurrent()

        assertFalse(state.saved)
        assertEquals(RecordProblem.NOT_SAVED, state.problem)
        assertEquals(RecordPhase.RECORDED, state.phase)
    }

    @Test
    fun `a microphone that can't record says so`() = runTest(main.dispatcher) {
        recorder.failure = AudioCaptureException(AudioCaptureException.Reason.NO_MICROPHONE)
        viewModel.onMicrophoneChecked(true)
        viewModel.onRecordToggle()
        runCurrent()

        assertEquals(RecordPhase.IDLE, state.phase)
        assertEquals(RecordProblem.NOT_RECORDED, state.problem)
    }

    @Test
    fun `Re-record and closing delete the take and start over`() = runTest(main.dispatcher) {
        viewModel.onMicrophoneChecked(true)
        viewModel.onRecordToggle()
        advanceUntilIdle()
        viewModel.onReRecord()
        runCurrent()
        assertEquals(RecordMelodyUiState(canRecord = true, nameNumber = 2), state)
        assertTrue(recorder.isDiscarded)

        viewModel.onRecordToggle()
        advanceTimeBy(1.seconds)
        viewModel.onClosed()
        advanceUntilIdle()
        assertEquals(RecordMelodyUiState(canRecord = true, nameNumber = 2), state)
        assertNull(recorder.take())
    }
}
