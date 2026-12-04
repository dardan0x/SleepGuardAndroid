package com.dardan.sleepguard.core.domain.storage

import com.dardan.sleepguard.core.domain.detection.DetectionSensitivity
import com.dardan.sleepguard.core.domain.recording.NightRecorder
import com.dardan.sleepguard.core.domain.rules.summary
import com.dardan.sleepguard.core.domain.usecase.SweepStorageUseCase
import com.dardan.sleepguard.core.testing.FakeClipFileStore
import com.dardan.sleepguard.core.testing.FakeNightRepository
import com.dardan.sleepguard.core.testing.FakePreferencesStore
import com.dardan.sleepguard.core.testing.FakeRecordingCheckpointStore
import com.dardan.sleepguard.core.testing.Sample
import java.io.IOException
import java.time.Clock
import java.time.ZoneOffset
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Test

/** When a sweep runs: a file no night names ("stray") is gone after a sweep and kept without one. */
@OptIn(ExperimentalCoroutinesApi::class) // runCurrent
class StorageSweeperTest {
    private val nights = FakeNightRepository()
    private val clips = FakeClipFileStore()
    private val preferences = FakePreferencesStore()
    private val recorder = MutableStateFlow<NightRecorder.State>(NightRecorder.State.Idle)
    private val sweeper = StorageSweeper(
        SweepStorageUseCase(
            nights,
            clips,
            FakeRecordingCheckpointStore(),
            preferences,
            recorder,
            Clock.fixed(Sample.start, ZoneOffset.UTC)
        ),
        preferences,
        nights,
        recorder
    )

    private fun TestScope.started() {
        backgroundScope.launch { sweeper.run() }
        runCurrent()
    }

    private fun addStray() {
        clips.stored["stray.wav"] = 1
    }

    private val swept: Boolean get() = "stray.wav" !in clips.stored

    @Test
    fun `sweeps when it starts`() = runTest {
        addStray()

        started()

        assertTrue(swept)
    }

    @Test
    fun `sweeps when a limit changes, not when another setting does`() = runTest {
        started()
        addStray()

        preferences.update { it.copy(sensitivity = DetectionSensitivity.HIGH) }
        runCurrent()
        assertFalse(swept)

        preferences.update { it.copy(maxDays = 7) }
        runCurrent()
        assertTrue(swept)
    }

    @Test
    fun `sweeps when a night is saved`() = runTest {
        started()
        addStray()

        val night = Sample.night()
        nights.save(night, night.summary(), "1")
        runCurrent()

        assertTrue(swept)
    }

    @Test
    fun `waits while a night is under way, and sweeps when it ends`() = runTest {
        started()
        recorder.value = NightRecorder.State.Recording(Sample.start, NightRecorder.Phase.LISTENING)
        addStray()

        preferences.update { it.copy(maxDays = 7) }
        runCurrent()
        assertFalse(swept)

        recorder.value = NightRecorder.State.Idle
        runCurrent()
        assertTrue(swept)
    }

    @Test
    fun `a failed sweep doesn't stop the next`() = runTest {
        clips.failure = IOException("can't list")
        started()
        addStray()

        preferences.update { it.copy(maxDays = 7) }
        runCurrent()

        assertTrue(swept)
    }
}
