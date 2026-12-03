package com.dardan.sleepguard

import android.content.Context
import android.os.BatteryManager
import com.dardan.sleepguard.adapter.audio.AudioAdapters
import com.dardan.sleepguard.adapter.persistence.PersistenceAdapters
import com.dardan.sleepguard.core.domain.port.AudioCapture
import com.dardan.sleepguard.core.domain.port.ClipFileStore
import com.dardan.sleepguard.core.domain.port.NightRepository
import com.dardan.sleepguard.core.domain.port.RecordingCheckpointStore
import kotlinx.coroutines.Dispatchers

/** The ports the app runs on, and what it asks the device: adapters in production, fakes in tests. */
class Infrastructure(
    val nights: NightRepository,
    val clips: ClipFileStore,
    val checkpoints: RecordingCheckpointStore,
    /** A microphone for one night. */
    val newCapture: () -> AudioCapture,
    /** Plugged in or full. */
    val isCharging: () -> Boolean
) {
    companion object {
        fun production(context: Context): Infrastructure {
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
                newCapture = audio::newCapture,
                isCharging = battery::isCharging
            )
        }
    }
}
