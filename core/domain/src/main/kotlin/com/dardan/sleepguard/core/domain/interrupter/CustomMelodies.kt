package com.dardan.sleepguard.core.domain.interrupter

import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

/** The rules for recordings someone makes as their own melody (SleepCore's `CustomMelodies`). */
public object CustomMelodies {
    /** A recording stops by itself at this length. */
    public val MAX_RECORDING_DURATION: Duration = 10.seconds

    /** Recordings' ids start here, clear of the built-ins. */
    public const val FIRST_ID: Int = 100

    /** The id for the next recording: never one already used, never below [FIRST_ID]. */
    public fun nextId(stored: Int, existing: List<Melody>): Int =
        maxOf(FIRST_ID, stored, (existing.maxOfOrNull { it.id } ?: 0) + 1)

    /** "custom_<id>.m4a". */
    public fun filename(id: Int): String = "custom_$id.m4a"

    /** The number in a new recording's default name ("My Sound 3"). */
    public fun nameNumber(existing: List<Melody>): Int = existing.size + 1
}
