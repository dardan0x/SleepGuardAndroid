package com.dardan.sleepguard.core.domain.detection

import com.dardan.sleepguard.core.domain.common.plus
import com.dardan.sleepguard.core.domain.common.since
import java.time.Instant
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds

/**
 * Turns readings that arrive at whatever rate capture delivers into the fixed 20 Hz
 * samples detection runs on, so every app feeds the same samples for the same sound.
 * Ported from SleepCore's `SampleDecimator`.
 *
 * Latest-value semantics: each window's sample is the most recent reading at its end.
 * Windows are anchored to the first reading's time, so they don't drift. After
 * [MAX_CATCH_UP_WINDOWS] missed windows (capture paused) the decimator re-anchors on
 * the next reading instead of emitting a burst of stale samples.
 */
public class SampleDecimator<Reading> {
    /** One emitted sample: the reading in effect at the end of its window. */
    public data class Sample<Reading>(val reading: Reading, val time: Instant)

    private var nextWindowEnd: Instant? = null
    private var latest: Reading? = null

    /** Adds a reading taken at [time]; the samples for every window that ended at or before it, oldest first. */
    public fun add(reading: Reading, time: Instant): List<Sample<Reading>> {
        val windowEnd = nextWindowEnd
        val previous = latest
        latest = reading
        return when {
            windowEnd == null -> restart(time)

            previous == null -> emptyList()

            // A pause, not jitter: start fresh from this reading.
            (time.since(windowEnd) / INTERVAL).toInt() > MAX_CATCH_UP_WINDOWS -> restart(time)

            else -> fill(windowEnd, time, previous, reading)
        }
    }

    private fun restart(time: Instant): List<Sample<Reading>> {
        nextWindowEnd = time + INTERVAL
        return emptyList()
    }

    private fun fill(from: Instant, time: Instant, previous: Reading, reading: Reading): List<Sample<Reading>> {
        val samples = mutableListOf<Sample<Reading>>()
        var windowEnd = from
        while (!windowEnd.isAfter(time)) {
            // The window ended before this reading arrived, so the previous one was
            // the most recent at its end. A reading exactly at the end counts.
            samples += Sample(if (windowEnd == time) reading else previous, windowEnd)
            windowEnd += INTERVAL
        }
        nextWindowEnd = windowEnd
        return samples
    }

    /** Forgets the window (a new night, or capture resumed after a pause). */
    public fun reset() {
        nextWindowEnd = null
        latest = null
    }

    public companion object {
        /** 20 Hz, as detection's thresholds and replay fixtures assume. */
        public val INTERVAL: Duration = 50.milliseconds

        /** Up to half a second of late buffers is filled in; longer is a pause. */
        public const val MAX_CATCH_UP_WINDOWS: Int = 10
    }
}
