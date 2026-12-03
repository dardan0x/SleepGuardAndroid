package com.dardan.sleepguard.feature.recording

import com.dardan.sleepguard.core.domain.recording.NightRecorder
import com.dardan.sleepguard.core.testing.MainDispatcherRule
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class CountdownViewModelTest {
    @get:Rule
    val main = MainDispatcherRule(StandardTestDispatcher())

    @Test
    fun `counts the seconds down to the night, once a second`() = runTest(main.dispatcher) {
        val harness = RecorderHarness(this)
        harness.begin(delayMinutes = 15)
        val viewModel = CountdownViewModel(harness.recorder, harness.clock)
        backgroundScope.launch { viewModel.seconds.collect {} }
        runCurrent()
        assertEquals(900, viewModel.seconds.value)

        testScheduler.advanceTimeBy(60_000)
        runCurrent()
        assertEquals(840, viewModel.seconds.value)
    }

    @Test
    fun `start now and cancel go to the night`() = runTest(main.dispatcher) {
        val harness = RecorderHarness(this)
        harness.begin(delayMinutes = 15)
        val viewModel = CountdownViewModel(harness.recorder, harness.clock)
        runCurrent()
        viewModel.onStartNow()
        runCurrent()
        assertIs<NightRecorder.State.Recording>(harness.recorder.state.value)

        harness.recorder.stop(keep = false)
        runCurrent()
        harness.begin(delayMinutes = 15)
        runCurrent()
        viewModel.onCancel()
        runCurrent()
        assertEquals(NightRecorder.State.Idle, harness.recorder.state.value)
    }
}
