package com.dardan.sleepguard.feature.recording

import java.time.Instant
import kotlin.math.sin

/** The bedside meter's bars, as the iOS app draws them: a level, rippled by time so the meter breathes. */
internal object BedsideLevels {
    private const val BARS = 9
    private const val EMPTY_DB = -60f
    private const val RANGE_DB = 40f
    private const val RIPPLE = 0.3
    private const val PHASE_PER_BAR = 1.3
    private const val PHASE_PER_SECOND = 5.0
    private const val MILLIS_PER_SECOND = 1000.0
    private const val MINIMUM = 0.1

    /** Nine heights in 0.1…1 around [db] (−60 dBFS empty, −20 full). */
    fun bars(db: Float, time: Instant): List<Float> {
        val base = ((db - EMPTY_DB) / RANGE_DB).coerceAtLeast(0f).toDouble()
        val seconds = time.toEpochMilli() / MILLIS_PER_SECOND
        return List(BARS) { index ->
            val ripple = sin(index * PHASE_PER_BAR + seconds * PHASE_PER_SECOND) * RIPPLE
            (base + ripple).coerceIn(MINIMUM, 1.0).toFloat()
        }
    }
}
