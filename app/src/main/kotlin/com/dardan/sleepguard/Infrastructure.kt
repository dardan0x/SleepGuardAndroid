package com.dardan.sleepguard

import android.content.Context
import android.os.BatteryManager
import com.dardan.sleepguard.adapter.audio.AudioAdapters
import com.dardan.sleepguard.adapter.persistence.PersistenceAdapters
import com.dardan.sleepguard.adapter.remoteconfig.RemoteConfigAdapters
import com.dardan.sleepguard.adapter.report.ReportAdapters
import com.dardan.sleepguard.core.domain.config.AppConfig
import com.dardan.sleepguard.core.domain.interrupter.InterrupterSounds
import com.dardan.sleepguard.core.domain.port.AppConfigSource
import com.dardan.sleepguard.core.domain.port.AudioCapture
import com.dardan.sleepguard.core.domain.port.ClipFileStore
import com.dardan.sleepguard.core.domain.port.ClipPlayer
import com.dardan.sleepguard.core.domain.port.ClipWaveformSource
import com.dardan.sleepguard.core.domain.port.ConfigOverrideStore
import com.dardan.sleepguard.core.domain.port.HealthStore
import com.dardan.sleepguard.core.domain.port.LifestyleLogStore
import com.dardan.sleepguard.core.domain.port.NightReportWriter
import com.dardan.sleepguard.core.domain.port.NightRepository
import com.dardan.sleepguard.core.domain.port.PreferencesStore
import com.dardan.sleepguard.core.domain.port.ProfileStore
import com.dardan.sleepguard.core.domain.port.RecordingCheckpointStore
import com.dardan.sleepguard.platform.FileSharing
import kotlin.time.Duration
import kotlin.time.Duration.Companion.hours
import kotlinx.coroutines.Dispatchers

/** The ports the app runs on, and what it asks the device: adapters in production, fakes in tests. */
class Infrastructure(
    val nights: NightRepository,
    val clips: ClipFileStore,
    val checkpoints: RecordingCheckpointStore,
    val preferences: PreferencesStore,
    /** The person's profile, on this device only. */
    val profiles: ProfileStore,
    /** The briefing survey's answers, on this device only. */
    val lifestyleLogs: LifestyleLogStore,
    /** A microphone for one night. */
    val newCapture: () -> AudioCapture,
    /** Plugged in or full. */
    val isCharging: () -> Boolean,
    /** A clip player for one player sheet (main thread). */
    val newClipPlayer: () -> ClipPlayer,
    val waveforms: ClipWaveformSource,
    /** Health Connect; `null` in a brand without it. */
    val health: HealthStore?,
    /** The Snore Interrupter's players, recorder and recordings; `null` in a brand without it. */
    val sounds: InterrupterSounds?,
    /** A night's PDF report. */
    val reports: NightReportWriter,
    /** Reports and clips to the share sheet, from the folders the adapters write. */
    val sharing: FileSharing,
    /** Remote configuration (ADR 0017): Firebase where the brand has its file, else the built-in values. */
    val config: AppConfigSource,
    /** Debug Config's local overrides: debug builds only; `null` in release, which has no such screen. */
    val configOverrides: ConfigOverrideStore?
) {
    companion object {
        fun production(context: Context, brand: BrandConfiguration): Infrastructure {
            val persistence = PersistenceAdapters(context, ioDispatcher = Dispatchers.IO)
            val audio = AudioAdapters(
                context,
                clipsDirectory = persistence.clipsDirectory,
                ioDispatcher = Dispatchers.IO,
                cpuDispatcher = Dispatchers.Default,
                microphoneStandIn = MicrophoneStandIn.file(context)
            )
            val report = ReportAdapters(context, ioDispatcher = Dispatchers.IO)
            val battery = context.getSystemService(BatteryManager::class.java)
            return Infrastructure(
                nights = persistence.nights,
                clips = persistence.clips,
                checkpoints = persistence.checkpoints,
                preferences = persistence.preferences,
                profiles = persistence.profile,
                lifestyleLogs = persistence.lifestyleLogs,
                newCapture = audio::newCapture,
                isCharging = battery::isCharging,
                newClipPlayer = audio::newClipPlayer,
                waveforms = audio.waveforms,
                health = brand.health?.store?.invoke(context),
                sounds = brand.interrupter?.invoke(context),
                reports = report.writer,
                sharing = FileSharing(reports = report.reportsDirectory, clips = persistence.clipsDirectory),
                config = RemoteConfigAdapters(
                    context,
                    defaults = AppConfig.defaults(brand.learn),
                    // iOS: every foreground fetches in debug builds, at most hourly in release.
                    minimumFetchInterval = if (BuildConfig.DEBUG) Duration.ZERO else 1.hours
                ).config,
                // A constant: R8 drops the store from release builds (checked by `check`).
                configOverrides = if (BuildConfig.DEBUG) persistence.configOverrides else null
            )
        }
    }
}
