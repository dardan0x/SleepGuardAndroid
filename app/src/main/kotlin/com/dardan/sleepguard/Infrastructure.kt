package com.dardan.sleepguard

import android.content.Context
import android.os.BatteryManager
import com.dardan.sleepguard.adapter.audio.AudioAdapters
import com.dardan.sleepguard.adapter.persistence.PersistenceAdapters
import com.dardan.sleepguard.core.domain.port.AudioCapture
import com.dardan.sleepguard.core.domain.port.ClipFileStore
import com.dardan.sleepguard.core.domain.port.ClipPlayer
import com.dardan.sleepguard.core.domain.port.ClipWaveformSource
import com.dardan.sleepguard.core.domain.port.HealthStore
import com.dardan.sleepguard.core.domain.port.MelodyPlayer
import com.dardan.sleepguard.core.domain.port.NightRepository
import com.dardan.sleepguard.core.domain.port.PreferencesStore
import com.dardan.sleepguard.core.domain.port.RecordingCheckpointStore
import kotlinx.coroutines.Dispatchers

/** The ports the app runs on, and what it asks the device: adapters in production, fakes in tests. */
class Infrastructure(
    val nights: NightRepository,
    val clips: ClipFileStore,
    val checkpoints: RecordingCheckpointStore,
    val preferences: PreferencesStore,
    /** A microphone for one night. */
    val newCapture: () -> AudioCapture,
    /** Plugged in or full. */
    val isCharging: () -> Boolean,
    /** A clip player for one player sheet (main thread). */
    val newClipPlayer: () -> ClipPlayer,
    val waveforms: ClipWaveformSource,
    /** Health Connect; `null` in a brand without it. */
    val health: HealthStore?,
    /** A Snore Interrupter player, for a night or a picker; `null` in a brand without it. */
    val newMelodyPlayer: (() -> MelodyPlayer)?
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
            val battery = context.getSystemService(BatteryManager::class.java)
            return Infrastructure(
                nights = persistence.nights,
                clips = persistence.clips,
                checkpoints = persistence.checkpoints,
                preferences = persistence.preferences,
                newCapture = audio::newCapture,
                isCharging = battery::isCharging,
                newClipPlayer = audio::newClipPlayer,
                waveforms = audio.waveforms,
                health = brand.health?.store?.invoke(context),
                newMelodyPlayer = brand.interrupter?.invoke(context)
            )
        }
    }
}
