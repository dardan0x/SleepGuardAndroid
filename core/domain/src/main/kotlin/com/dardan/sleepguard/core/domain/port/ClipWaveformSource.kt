package com.dardan.sleepguard.core.domain.port

import kotlin.time.Duration

/**
 * A clip's waveform for the player: its audio as 0..1 bars
 * ([com.dardan.sleepguard.core.domain.playback.WaveformAccumulator]). Implemented by
 * `:adapter:audio`, which decodes the file. Main-safe.
 */
public interface ClipWaveformSource {
    /** The bars of the clip [fileName] over its first [length]. Empty when it can't be read. */
    public suspend fun waveform(fileName: String, length: Duration): List<Float>
}
