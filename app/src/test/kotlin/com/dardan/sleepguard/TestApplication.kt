package com.dardan.sleepguard

import com.dardan.sleepguard.core.domain.config.AppConfig
import com.dardan.sleepguard.core.domain.interrupter.InterrupterSounds
import com.dardan.sleepguard.core.domain.port.AppConfigSource
import com.dardan.sleepguard.core.domain.port.ConfigOverrideStore
import com.dardan.sleepguard.core.domain.settings.SleepPreferences
import com.dardan.sleepguard.core.testing.FakeAppConfigSource
import com.dardan.sleepguard.core.testing.FakeAudioCapture
import com.dardan.sleepguard.core.testing.FakeClipFileStore
import com.dardan.sleepguard.core.testing.FakeClipPlayer
import com.dardan.sleepguard.core.testing.FakeClipWaveformSource
import com.dardan.sleepguard.core.testing.FakeConfigOverrideStore
import com.dardan.sleepguard.core.testing.FakeCustomMelodyStore
import com.dardan.sleepguard.core.testing.FakeHealthStore
import com.dardan.sleepguard.core.testing.FakeLifestyleLogStore
import com.dardan.sleepguard.core.testing.FakeMelodyPlayer
import com.dardan.sleepguard.core.testing.FakeMelodyRecorder
import com.dardan.sleepguard.core.testing.FakeNightReportWriter
import com.dardan.sleepguard.core.testing.FakeNightRepository
import com.dardan.sleepguard.core.testing.FakePreferencesStore
import com.dardan.sleepguard.core.testing.FakeProfileStore
import com.dardan.sleepguard.core.testing.FakeRecordingCheckpointStore
import com.dardan.sleepguard.platform.FileSharing
import java.io.File

/**
 * Every port as an in-memory fake (Debug Config's overrides too: unit tests run the debug build);
 * charging; onboarding already finished unless [onboarded] is false; a health store and the Snore
 * Interrupter's sounds when this brand has them.
 */
fun fakeInfrastructure(
    onboarded: Boolean = true,
    config: AppConfigSource = FakeAppConfigSource(AppConfig.defaults(Brand.configuration.learn)),
    configOverrides: ConfigOverrideStore? = FakeConfigOverrideStore()
): Infrastructure = Infrastructure(
    FakeNightRepository(),
    FakeClipFileStore(),
    FakeRecordingCheckpointStore(),
    FakePreferencesStore(SleepPreferences(hasCompletedOnboarding = onboarded)),
    FakeProfileStore(),
    FakeLifestyleLogStore(),
    newCapture = ::FakeAudioCapture,
    isCharging = { true },
    newClipPlayer = ::FakeClipPlayer,
    waveforms = FakeClipWaveformSource(),
    health = Brand.configuration.health?.let { FakeHealthStore() },
    sounds = Brand.configuration.interrupter?.let {
        InterrupterSounds(::FakeMelodyPlayer, ::FakeMelodyRecorder, FakeCustomMelodyStore())
    },
    reports = FakeNightReportWriter(),
    sharing = FileSharing(reports = File("reports"), clips = File("clips")),
    config = config,
    configOverrides = configOverrides
)

/**
 * The app on fakes, for Robolectric tests of the Activity: no database or file work on threads
 * Compose's idling doesn't track, so a screen has its data when the test looks.
 */
class TestApplication : SleepGuardApplication() {
    override fun infrastructure(): Infrastructure = fakeInfrastructure()
}
