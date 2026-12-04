package com.dardan.sleepguard.feature.recording

import com.dardan.sleepguard.core.domain.model.Night
import com.dardan.sleepguard.core.domain.recording.NightRecorder
import com.dardan.sleepguard.core.domain.settings.SleepPreferences
import com.dardan.sleepguard.core.domain.usecase.CommitNightUseCase
import com.dardan.sleepguard.core.testing.FakeHealthStore
import com.dardan.sleepguard.core.testing.FakeNightRepository
import com.dardan.sleepguard.core.testing.FakePreferencesStore
import com.dardan.sleepguard.core.testing.MainDispatcherRule
import com.dardan.sleepguard.core.testing.Sample
import java.io.IOException
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test

class SessionSummaryViewModelTest {
    @get:Rule
    val main = MainDispatcherRule()

    private val nights = FakeNightRepository()
    private val preferences = FakePreferencesStore(SleepPreferences(syncToHealth = true))
    private val health = FakeHealthStore(writable = true)

    private fun TestScope.summary(night: Night): Pair<RecorderHarness, SessionSummaryViewModel> {
        val harness = RecorderHarness(this)
        harness.recorder.recovered(night)
        val viewModel = SessionSummaryViewModel(
            night,
            harness.recorder,
            CommitNightUseCase(nights, harness.checkpoints, preferences, health),
            harness.discard
        )
        return harness to viewModel
    }

    @Test
    fun `saving keeps the night and ends it`() = runTest {
        val night = Sample.night(hours = 8.0)
        val (harness, viewModel) = summary(night)
        viewModel.onSave()
        assertEquals(listOf(night.id), nights.observeSummaries().first().map { it.id })
        assertEquals(NightRecorder.State.Idle, harness.recorder.state.value)
    }

    @Test
    fun `a night Health Connect refuses is still saved, and the summary ends without an alert`() = runTest {
        health.failure = IOException("Health Connect")
        val night = Sample.night(hours = 8.0)
        val (harness, viewModel) = summary(night)
        viewModel.onSave()
        assertEquals(listOf(night.id), nights.observeSummaries().first().map { it.id })
        assertEquals(NightRecorder.State.Idle, harness.recorder.state.value)
        assertEquals(null, viewModel.uiState.value.alert)
    }

    @Test
    fun `a night under the minimum can't be saved`() = runTest {
        val (harness, viewModel) = summary(Sample.night(hours = 0.25))
        viewModel.onSave()
        assertEquals(SummaryAlert.TOO_SHORT, viewModel.uiState.value.alert)
        assertIs<NightRecorder.State.Finished>(harness.recorder.state.value)
    }

    @Test
    fun `a failed save is said, and the night stays to try again`() = runTest {
        val (harness, viewModel) = summary(Sample.night(hours = 8.0))
        nights.failure = IOException("disk full")
        viewModel.onSave()
        assertEquals(SummaryAlert.SAVE_FAILED, viewModel.uiState.value.alert)
        assertEquals(false, viewModel.uiState.value.busy)
        assertIs<NightRecorder.State.Finished>(harness.recorder.state.value)
    }

    @Test
    fun `discarding removes its clips and checkpoint, and ends it`() = runTest {
        val night = Sample.night(events = listOf(Sample.event(60.seconds, clipFileName = "a.m4a")))
        val (harness, viewModel) = summary(night)
        viewModel.onDiscard()
        assertEquals(listOf("a.m4a"), harness.clips.removed)
        assertEquals(1, harness.checkpoints.clears)
        assertEquals(NightRecorder.State.Idle, harness.recorder.state.value)
    }
}
