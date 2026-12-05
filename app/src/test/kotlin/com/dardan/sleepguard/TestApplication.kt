package com.dardan.sleepguard

import com.dardan.sleepguard.core.domain.settings.SleepPreferences
import com.dardan.sleepguard.core.testing.FakeAudioCapture
import com.dardan.sleepguard.core.testing.FakeClipFileStore
import com.dardan.sleepguard.core.testing.FakeClipPlayer
import com.dardan.sleepguard.core.testing.FakeClipWaveformSource
import com.dardan.sleepguard.core.testing.FakeHealthStore
import com.dardan.sleepguard.core.testing.FakeMelodyPlayer
import com.dardan.sleepguard.core.testing.FakeNightRepository
import com.dardan.sleepguard.core.testing.FakePreferencesStore
import com.dardan.sleepguard.core.testing.FakeRecordingCheckpointStore

/**
 * Every port as an in-memory fake, charging; onboarding already finished unless [onboarded] is
 * false; a health store and melody players when this brand has them.
 */
fun fakeInfrastructure(onboarded: Boolean = true): Infrastructure = Infrastructure(
    FakeNightRepository(),
    FakeClipFileStore(),
    FakeRecordingCheckpointStore(),
    FakePreferencesStore(SleepPreferences(hasCompletedOnboarding = onboarded)),
    newCapture = ::FakeAudioCapture,
    isCharging = { true },
    newClipPlayer = ::FakeClipPlayer,
    waveforms = FakeClipWaveformSource(),
    health = Brand.configuration.health?.let { FakeHealthStore() },
    newMelodyPlayer = Brand.configuration.interrupter?.let { ::FakeMelodyPlayer }
)

/**
 * The app on fakes, for Robolectric tests of the Activity: no database or file work on threads
 * Compose's idling doesn't track, so a screen has its data when the test looks.
 */
class TestApplication : SleepGuardApplication() {
    override fun infrastructure(): Infrastructure = fakeInfrastructure()
}
