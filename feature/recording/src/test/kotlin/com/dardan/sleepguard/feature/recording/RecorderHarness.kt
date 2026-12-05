package com.dardan.sleepguard.feature.recording

import com.dardan.sleepguard.core.domain.interrupter.InterrupterSounds
import com.dardan.sleepguard.core.domain.recording.NightRecorder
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
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope

/** A clock that reads the test scheduler: virtual time moves it. */
internal class SchedulerClock(private val scope: TestScope) : Clock() {
    override fun getZone(): ZoneId = ZoneOffset.UTC

    override fun withZone(zone: ZoneId): Clock = this

    @OptIn(ExperimentalCoroutinesApi::class)
    override fun instant(): Instant = Sample.start.plusMillis(scope.testScheduler.currentTime)
}

/** A real [NightRecorder] on fakes, with the service's part run in the test's background scope. */
internal class RecorderHarness(private val scope: TestScope) {
    val clock = SchedulerClock(scope)
    val capture = FakeAudioCapture()
    val checkpoints = FakeRecordingCheckpointStore()
    val clips = FakeClipFileStore()
    val preferences = FakePreferencesStore()
    val discard = DiscardRecordingUseCase(checkpoints, clips)
    val melodies = FakeMelodyPlayer()
    val recordings = FakeCustomMelodyStore()
    val recorder = NightRecorder(
        newCapture = { capture },
        checkpoints = checkpoints,
        discardRecording = discard,
        dispatcher = StandardTestDispatcher(scope.testScheduler),
        clock = clock,
        preferences = preferences,
        sounds = InterrupterSounds({ melodies }, ::FakeMelodyRecorder, recordings)
    )

    /** What the app does on Start: the night, then the service running it. */
    fun begin(delayMinutes: Int = 0) {
        recorder.begin(delayMinutes)
        scope.backgroundScope.launch { recorder.run(this) }
    }
}
