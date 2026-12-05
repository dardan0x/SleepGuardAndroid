package com.dardan.sleepguard.feature.recording

import com.dardan.sleepguard.core.domain.interrupter.Melody
import com.dardan.sleepguard.core.domain.interrupter.SnoreInterrupterMode
import com.dardan.sleepguard.core.domain.recording.AudioCaptureException
import com.dardan.sleepguard.core.domain.recording.CaptureSample
import com.dardan.sleepguard.core.domain.recording.InterrupterStatus
import com.dardan.sleepguard.core.domain.recording.NightRecorder
import com.dardan.sleepguard.core.domain.settings.SleepPreferences
import com.dardan.sleepguard.core.testing.MainDispatcherRule
import com.dardan.sleepguard.core.testing.Sample
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.minutes
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class BedsideClockViewModelTest {
    @get:Rule
    val main = MainDispatcherRule(StandardTestDispatcher())

    private fun TestScope.recording(): Pair<RecorderHarness, BedsideClockViewModel> {
        val harness = RecorderHarness(this)
        harness.begin()
        val viewModel = BedsideClockViewModel(harness.recorder, harness.clock)
        backgroundScope.launch { viewModel.uiState.collect {} }
        runCurrent()
        return harness to viewModel
    }

    @Test
    fun `shows how long the night has recorded, and Stop once it listens`() = runTest(main.dispatcher) {
        val (_, viewModel) = recording()
        assertTrue(viewModel.uiState.value.canStop)
        testScheduler.advanceTimeBy(12.minutes.inWholeMilliseconds)
        runCurrent()
        assertEquals(12.minutes, viewModel.uiState.value.elapsed)
    }

    @Test
    fun `stop after the minimum keeps the night for the summary`() = runTest(main.dispatcher) {
        val (harness, viewModel) = recording()
        testScheduler.advanceTimeBy(31.minutes.inWholeMilliseconds)
        viewModel.onStop()
        runCurrent()
        assertIs<NightRecorder.State.Finished>(harness.recorder.state.value)
    }

    @Test
    fun `stop before the minimum asks first`() = runTest(main.dispatcher) {
        val (harness, viewModel) = recording()
        testScheduler.advanceTimeBy(5.minutes.inWholeMilliseconds)
        viewModel.onStop()
        runCurrent()
        assertEquals(BedsideAlert.EARLY_STOP, viewModel.uiState.value.alert)

        viewModel.onKeepRecording()
        runCurrent()
        assertNull(viewModel.uiState.value.alert)
        assertIs<NightRecorder.State.Recording>(harness.recorder.state.value)

        viewModel.onStop()
        viewModel.onStopAnyway()
        runCurrent()
        assertEquals(NightRecorder.State.Idle, harness.recorder.state.value)
        assertEquals(1, harness.checkpoints.clears)
    }

    @Test
    fun `a microphone that never started is reported, then the night is gone`() = runTest(main.dispatcher) {
        val harness = RecorderHarness(this)
        harness.capture.startError = AudioCaptureException(AudioCaptureException.Reason.NO_MICROPHONE)
        harness.begin()
        val viewModel = BedsideClockViewModel(harness.recorder, harness.clock)
        backgroundScope.launch { viewModel.uiState.collect {} }
        runCurrent()
        assertEquals(BedsideAlert.START_FAILED, viewModel.uiState.value.alert)
        assertFalse(viewModel.uiState.value.canStop)

        viewModel.onFailureAcknowledged()
        assertEquals(NightRecorder.State.Idle, harness.recorder.state.value)
    }

    @Test
    fun `with the interrupter on, the clock shows it, and its Stop and Mute reach the night`() =
        runTest(main.dispatcher) {
            val harness = RecorderHarness(this)
            harness.preferences.current.value = SleepPreferences(interrupterMode = SnoreInterrupterMode.ALWAYS)
            harness.begin()
            val viewModel = BedsideClockViewModel(harness.recorder, harness.clock)
            backgroundScope.launch { viewModel.uiState.collect {} }
            runCurrent()
            assertEquals(InterrupterStatus(), viewModel.uiState.value.interrupter)

            for (millis in 0L..400L step 50) {
                harness.capture.send(CaptureSample(Sample.at(millis.milliseconds), -35f, -35f, 0f, 0.6f, 0f))
            }
            runCurrent()
            assertEquals(Melody.DEFAULT_ID, viewModel.uiState.value.interrupter?.playing?.id)

            viewModel.onStopMelody()
            runCurrent()
            assertNull(harness.melodies.playing)
            viewModel.onMuteMelody()
            runCurrent()
            assertEquals(InterrupterStatus(muted = true), viewModel.uiState.value.interrupter)
        }

    @Test
    fun `with the interrupter off, the clock has none`() = runTest(main.dispatcher) {
        val (_, viewModel) = recording()
        assertNull(viewModel.uiState.value.interrupter)
    }
}
