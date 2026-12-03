package com.dardan.sleepguard.core.domain.recording

import java.time.Instant
import java.util.Locale

/**
 * The wait before a night starts recording, for someone who needs time to fall
 * asleep: the app counts down, keeps the microphone warm and starts the night at
 * zero. Ported from SleepCore's `RecordingDelay`.
 */
public object RecordingDelay {
    /** The choices on the prestart screen, in minutes. 0 is off. */
    public val options: List<Int> = listOf(0, 15, 30, 45, 60)

    /** A stored value that isn't one of the options becomes off. */
    public fun valid(minutes: Int): Int = if (minutes in options) minutes else 0

    /** Whole seconds left until [target], rounded up, never below zero. */
    public fun secondsLeft(target: Instant, now: Instant): Int {
        val millis = java.time.Duration.between(now, target).toMillis()
        return if (millis <= 0) 0 else Math.ceilDiv(millis, MILLIS_PER_SECOND).toInt()
    }

    /** "29:59": minutes and seconds, two digits each. */
    public fun countdownText(seconds: Int): String {
        val clamped = maxOf(0, seconds)
        return String.format(Locale.ROOT, "%02d:%02d", clamped / SECONDS_PER_MINUTE, clamped % SECONDS_PER_MINUTE)
    }

    private const val MILLIS_PER_SECOND = 1000L
    private const val SECONDS_PER_MINUTE = 60
}
