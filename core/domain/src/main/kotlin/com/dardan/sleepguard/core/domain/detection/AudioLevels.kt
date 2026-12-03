package com.dardan.sleepguard.core.domain.detection

import kotlin.math.abs
import kotlin.math.log10
import kotlin.math.max
import kotlin.math.sqrt

/**
 * Loudness of one buffer of samples, in dBFS (0 = digital full scale). The
 * detection thresholds are calibrated against exactly these numbers.
 * Ported from SleepCore's `AudioLevels`.
 */
public object AudioLevels {
    /** What an empty or silent buffer reads as. */
    public const val FLOOR_DB: Float = -160f

    private const val MIN_AMPLITUDE = 1e-10f
    private const val DECIBELS_PER_DECADE = 20f

    /** Root-mean-square level: average energy. Samples are −1…1. */
    public fun rmsDb(samples: FloatArray, count: Int = samples.size): Float {
        if (count <= 0) return FLOOR_DB
        var sum = 0f
        for (index in 0 until count) sum += samples[index] * samples[index]
        return decibels(sqrt(sum / count))
    }

    /** Peak level: the loudest sample. Better than RMS for impulsive sounds like snoring. */
    public fun peakDb(samples: FloatArray, count: Int = samples.size): Float {
        if (count <= 0) return FLOOR_DB
        var peak = 0f
        for (index in 0 until count) peak = max(peak, abs(samples[index]))
        return decibels(peak)
    }

    private fun decibels(amplitude: Float): Float = DECIBELS_PER_DECADE * log10(max(amplitude, MIN_AMPLITUDE))
}
