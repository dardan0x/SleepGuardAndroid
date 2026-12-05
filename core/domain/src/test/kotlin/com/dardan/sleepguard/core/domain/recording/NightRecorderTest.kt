package com.dardan.sleepguard.core.domain.recording

import com.dardan.sleepguard.core.domain.interrupter.InterrupterSounds
import com.dardan.sleepguard.core.domain.interrupter.Melody
import com.dardan.sleepguard.core.domain.interrupter.SnoreInterrupterMode
import com.dardan.sleepguard.core.domain.model.Night
import com.dardan.sleepguard.core.domain.model.SoundCategory
import com.dardan.sleepguard.core.domain.recording.NightRecorder.Phase
import com.dardan.sleepguard.core.domain.recording.NightRecorder.State
import com.dardan.sleepguard.core.domain.settings.SleepPreferences
import com.dardan.sleepguard.core.domain.usecase.DiscardRecordingUseCase
import com.dardan.sleepguard.core.testing.FakeAudioCapture
import com.dardan.sleepguard.core.testing.FakeClipFileStore
import com.dardan.sleepguard.core.testing.FakeCustomMelodyStore
import com.dardan.sleepguard.core.testing.FakeMelodyPlayer
import com.dardan.sleepguard.core.testing.FakeMelodyRecorder
import com.dardan.sleepguard.core.testing.FakePreferencesStore
import com.dardan.sleepguard.core.testing.FakeRecordingCheckpointStore
import com.dardan.sleepguard.core.testing.Sample
import java.time.Clock
import java.time.Instant
import java.time.ZoneId
import java.time.ZoneOffset
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.time.Duration.Companion.minutes
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest

/**
 * The night's steps, in virtual time: the clock reads the test scheduler. The service runs in
 * `backgroundScope`, which `advanceUntilIdle` skips, so the tests run what is due with `runCurrent`.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class NightRecorderTest {
    private class SchedulerClock(private val scope: TestScope) : Clock() {
        override fun getZone(): ZoneId = ZoneOffset.UTC

        override fun withZone(zone: ZoneId): Clock = this

        override fun instant(): Instant = Sample.start.plusMillis(scope.testScheduler.currentTime)
    }

    private class Harness(val scope: TestScope) {
        val capture = FakeAudioCapture()
        val checkpoints = FakeRecordingCheckpointStore()
        val clips = FakeClipFileStore()
        val preferences = FakePreferencesStore()
        val melodies = FakeMelodyPlayer()
        val recordings = FakeCustomMelodyStore()
        val recorder = NightRecorder(
            newCapture = { capture },
            checkpoints = checkpoints,
            discardRecording = DiscardRecordingUseCase(checkpoints, clips),
            dispatcher = StandardTestDispatcher(scope.testScheduler),
            clock = SchedulerClock(scope),
            preferences = preferences,
            sounds = InterrupterSounds({ melodies }, ::FakeMelodyRecorder, recordings)
        )

        /** A few readings, 50 ms apart from the night's start: the decimator holds the first back. */
        fun feed(db: Float) {
            for (millis in 0L..200L step 50) capture.send(reading(millis, db))
            scope.runCurrent()
        }

        /** Sustained snoring from the night's start. */
        fun snore() {
            for (millis in 0L..400L step 50) capture.send(reading(millis, -35f, snore = 0.6f))
            scope.runCurrent()
        }

        /** What the recording service does: runs the night in its own scope. */
        fun runInService() = scope.backgroundScope.launch { recorder.run(this) }
    }

    @Test
    fun `without a delay the night records at once, and a kept night goes to the summary`() = runTest {
        val harness = Harness(this)
        harness.recorder.begin(delayMinutes = 0)
        harness.runInService()
        runCurrent()
        assertEquals(State.Recording(Sample.start, Phase.LISTENING), harness.recorder.state.value)

        testScheduler.advanceTimeBy(40.minutes.inWholeMilliseconds)
        harness.recorder.stop(keep = true)
        runCurrent()

        val finished = assertIs<State.Finished>(harness.recorder.state.value)
        assertEquals(Sample.start, finished.night.start)
        assertEquals(40.minutes, finished.night.duration)
        assertEquals(Night.EndReason.STOPPED, finished.night.endReason)
        assertEquals(FakeAudioCapture.Call.Stop, harness.capture.calls.last())
    }

    @Test
    fun `with the interrupter on, the night shows its melody, and Stop and Mute reach it`() = runTest {
        val harness = Harness(this)
        harness.preferences.current.value = SleepPreferences(interrupterMode = SnoreInterrupterMode.ALWAYS)
        harness.recorder.begin(delayMinutes = 0)
        harness.runInService()
        runCurrent()
        assertEquals(InterrupterStatus(), recording(harness).interrupter)

        harness.snore()
        assertEquals(Melody.DEFAULT_ID, recording(harness).interrupter?.playing?.id)
        harness.recorder.stopMelody()
        runCurrent()
        assertEquals(InterrupterStatus(), recording(harness).interrupter)

        harness.recorder.muteMelody()
        runCurrent()
        assertEquals(InterrupterStatus(muted = true), recording(harness).interrupter)
    }

    @Test
    fun `the night plays one's own recording when it is the one chosen`() = runTest {
        val harness = Harness(this)
        val mine = Melody(100, "custom_100.m4a", customName = "My Sound 1")
        harness.recordings.recordings.value = listOf(mine)
        harness.preferences.current.value =
            SleepPreferences(interrupterMode = SnoreInterrupterMode.ALWAYS, melodyId = mine.id)
        harness.recorder.begin(delayMinutes = 0)
        harness.runInService()
        runCurrent()
        harness.snore()

        assertEquals(mine, harness.melodies.starts.single().first)
    }

    @Test
    fun `recordings that can't be read still leave the default melody`() = runTest {
        val harness = Harness(this)
        harness.recordings.failure = java.io.IOException("unreadable")
        harness.preferences.current.value =
            SleepPreferences(interrupterMode = SnoreInterrupterMode.ALWAYS, melodyId = 100)
        harness.recorder.begin(delayMinutes = 0)
        harness.runInService()
        runCurrent()
        harness.snore()

        assertEquals(Melody.DEFAULT_ID, harness.melodies.starts.single().first.id)
    }

    @Test
    fun `with the interrupter off, the night has none`() = runTest {
        val harness = Harness(this)
        harness.recorder.begin(delayMinutes = 0)
        harness.runInService()
        harness.snore()

        assertNull(recording(harness).interrupter)
        assertEquals(emptyList(), harness.melodies.starts)
    }

    private fun recording(harness: Harness) = assertIs<State.Recording>(harness.recorder.state.value)

    @Test
    fun `the delay waits until its target, then records from then`() = runTest {
        val harness = Harness(this)
        harness.recorder.begin(delayMinutes = 15)
        harness.runInService()
        runCurrent()
        assertEquals(State.Waiting(Sample.start.plusSeconds(15 * 60)), harness.recorder.state.value)

        testScheduler.advanceTimeBy(15.minutes.inWholeMilliseconds + 1)
        runCurrent()
        val recording = assertIs<State.Recording>(harness.recorder.state.value)
        assertEquals(Sample.start.plusSeconds(15 * 60), recording.start)
    }

    @Test
    fun `start now ends the delay early`() = runTest {
        val harness = Harness(this)
        harness.recorder.begin(delayMinutes = 30)
        harness.runInService()
        testScheduler.advanceTimeBy(60_000)
        harness.recorder.startNow()
        runCurrent()
        assertEquals(Sample.start.plusSeconds(60), assertIs<State.Recording>(harness.recorder.state.value).start)
    }

    @Test
    fun `cancelling the delay leaves no night and never opens the microphone`() = runTest {
        val harness = Harness(this)
        harness.recorder.begin(delayMinutes = 30)
        harness.runInService()
        harness.recorder.cancel()
        runCurrent()
        assertEquals(State.Idle, harness.recorder.state.value)
        assertEquals(emptyList(), harness.capture.calls)
    }

    @Test
    fun `a microphone that doesn't start is reported until acknowledged`() = runTest {
        val harness = Harness(this)
        harness.capture.startError = AudioCaptureException(AudioCaptureException.Reason.NO_MICROPHONE)
        harness.recorder.begin(delayMinutes = 0)
        harness.runInService()
        runCurrent()
        assertEquals(State.Recording(Sample.start, Phase.FAILED), harness.recorder.state.value)

        harness.recorder.acknowledgeFailure()
        assertEquals(State.Idle, harness.recorder.state.value)
    }

    @Test
    fun `a night stopped early is discarded, checkpoint included`() = runTest {
        val harness = Harness(this)
        harness.recorder.begin(delayMinutes = 0)
        harness.runInService()
        runCurrent()
        harness.feed(db = -40f)
        testScheduler.advanceTimeBy(60_000)
        harness.recorder.stop(keep = false)
        runCurrent()
        assertEquals(State.Idle, harness.recorder.state.value)
        assertNull(harness.checkpoints.night)
    }

    @Test
    fun `the screens see the live snapshot`() = runTest {
        val harness = Harness(this)
        harness.recorder.begin(delayMinutes = 0)
        harness.runInService()
        runCurrent()
        harness.feed(db = -35f)
        runCurrent()
        val recording = assertIs<State.Recording>(harness.recorder.state.value)
        assertEquals(-35f, recording.snapshot?.db)
    }

    @Test
    fun `a night abandoned by the service leaves the app idle, its checkpoint kept`() = runTest {
        val harness = Harness(this)
        harness.recorder.begin(delayMinutes = 0)
        val service = harness.runInService()
        runCurrent()
        harness.feed(db = -40f)
        service.cancel()
        runCurrent()
        assertEquals(State.Idle, harness.recorder.state.value)
        assertEquals(Sample.start, harness.checkpoints.night?.start)
    }

    @Test
    fun `a night the system won't let record is reported like a microphone that didn't start`() = runTest {
        val harness = Harness(this)
        harness.recorder.begin(delayMinutes = 15)
        harness.recorder.couldNotStart()
        assertEquals(State.Recording(Sample.start, Phase.FAILED), harness.recorder.state.value)
        harness.recorder.acknowledgeFailure()
        assertEquals(State.Idle, harness.recorder.state.value)
    }

    @Test
    fun `a recovered night goes to the summary, and finishing returns to idle`() = runTest {
        val harness = Harness(this)
        val night = Sample.night()
        harness.recorder.recovered(night)
        assertEquals(State.Finished(night), harness.recorder.state.value)
        harness.recorder.finish()
        assertEquals(State.Idle, harness.recorder.state.value)
    }

    @Test
    fun `the night detects with the settings stored when it starts`() = runTest {
        for (sleepTalking in listOf(false, true)) {
            val harness = Harness(this)
            harness.preferences.current.value = SleepPreferences(detectSleepTalking = sleepTalking)
            harness.recorder.begin(delayMinutes = 0)
            harness.runInService()
            runCurrent()
            for (millis in 0L..2_000L step 50) harness.capture.send(reading(millis, db = -40f, speech = 0.8f))
            runCurrent()
            harness.recorder.stop(keep = true)
            runCurrent()

            val night = assertIs<State.Finished>(harness.recorder.state.value).night
            val talking = night.events.count { it.category == SoundCategory.SLEEP_TALKING }
            assertEquals(if (sleepTalking) 1 else 0, talking, "sleep talking $sleepTalking")
        }
    }
}
