package com.dardan.sleepguard.core.domain.model

import kotlin.time.Duration

/**
 * A continuous stretch of sound inside an event, as offsets from the event's start.
 * Bursts separated by brief gaps (under 3 s) make one event; their sum is the
 * event's measured sound.
 */
public data class SnoreBurst(val startOffset: Duration, val endOffset: Duration) {
    val duration: Duration get() = endOffset - startOffset
}

public enum class SoundCategory { SNORING, SLEEP_TALKING, COUGHING, NOISE, OTHER }

/** Declared quietest first, so `compareTo` orders by loudness, as SleepCore's `rank` does. */
public enum class SnoreIntensity { QUIET, LIGHT, LOUD, EPIC }

/**
 * A time the microphone wasn't listening, as an offset from the night's start:
 * the Snore Interrupter played ([Kind.MELODY]) or the system took capture away
 * ([Kind.INTERRUPTION], a call).
 */
public data class RecordingGap(
    val startOffset: Duration,
    val duration: Duration,
    /** Snoring resumed after the gap; only such melody gaps count as snoring. */
    val snoringResumed: Boolean = true,
    val kind: Kind = Kind.MELODY
) {
    public enum class Kind {
        /** The Snore Interrupter paused the microphone while its melody played. Snoring may have continued. */
        MELODY,

        /** Capture stopped (a call, another app). Nothing was measured, so the score leaves this time out. */
        INTERRUPTION
    }
}
