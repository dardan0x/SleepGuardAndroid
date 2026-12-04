package com.dardan.sleepguard

import com.dardan.sleepguard.core.testing.FakeAudioCapture
import com.dardan.sleepguard.core.testing.FakeClipFileStore
import com.dardan.sleepguard.core.testing.FakeClipPlayer
import com.dardan.sleepguard.core.testing.FakeClipWaveformSource
import com.dardan.sleepguard.core.testing.FakeNightRepository
import com.dardan.sleepguard.core.testing.FakePreferencesStore
import com.dardan.sleepguard.core.testing.FakeRecordingCheckpointStore

/** Every port as an in-memory fake, charging. */
fun fakeInfrastructure(): Infrastructure = Infrastructure(
    FakeNightRepository(),
    FakeClipFileStore(),
    FakeRecordingCheckpointStore(),
    FakePreferencesStore(),
    newCapture = ::FakeAudioCapture,
    isCharging = { true },
    newClipPlayer = ::FakeClipPlayer,
    waveforms = FakeClipWaveformSource()
)

/**
 * The app on fakes, for Robolectric tests of the Activity: no database or file work on threads
 * Compose's idling doesn't track, so a screen has its data when the test looks.
 */
class TestApplication : SleepGuardApplication() {
    override fun infrastructure(): Infrastructure = fakeInfrastructure()
}
