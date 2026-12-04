package com.dardan.sleepguard.core.domain.playback

import kotlin.math.log10

/**
 * The optional "enhanced audio" treatment of a clip at playback (SleepCore's
 * `PlaybackEnhancement` and `PlaybackGain`): a band-pass that keeps snoring and drops
 * rumble and hiss, and a boost that brings the clip's loudest sample to −3 dBFS.
 * The saved files are never changed.
 */
public object PlaybackEnhancement {
    /** Removes HVAC rumble and 50/60 Hz mains hum. */
    public const val HIGH_PASS_HZ: Float = 80f

    /** Removes broadband microphone hiss. Snoring lives at 100 Hz–1 kHz. */
    public const val LOW_PASS_HZ: Float = 1500f
}

public object PlaybackGain {
    /** −3 dBFS. */
    public const val TARGET_PEAK: Float = 0.708f

    /** The filter's headroom. */
    public const val MAX_BOOST_DB: Float = 24f

    /**
     * The boost, in dB, that brings a clip whose loudest sample is [peak] (0..1) to
     * [TARGET_PEAK]: never negative (never quieter), at most [MAX_BOOST_DB], 0 for a
     * silent clip.
     */
    public fun boostDb(peak: Float): Float {
        if (peak <= 0f) return 0f
        return (DB_PER_DECADE * log10(TARGET_PEAK / peak)).coerceIn(0f, MAX_BOOST_DB)
    }

    private const val DB_PER_DECADE = 20f
}
