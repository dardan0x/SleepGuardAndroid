package com.dardan.sleepguard.core.domain.interrupter

import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

/**
 * How long the Snore Interrupter plays its melody once snoring is detected (SleepCore's
 * `SnoreInterrupterMode`). [stored] is the value SleepGuard stores, so a saved choice reads back.
 */
public enum class SnoreInterrupterMode(
    public val stored: String,
    /**
     * How long one play lasts at most; `null` when it isn't cut short (off, or looping until
     * stopped). The melody also ends when its file does.
     */
    public val playDuration: Duration?
) {
    NEVER("never", null),
    ALWAYS("always", null),
    FIVE_SECONDS("fiveSeconds", 5.seconds),
    FIFTEEN_SECONDS("fifteenSeconds", 15.seconds),
    THIRTY_SECONDS("thirtySeconds", 30.seconds),
    SIXTY_SECONDS("sixtySeconds", 60.seconds);

    /** Whether the interrupter plays at all. */
    public val isOn: Boolean get() = this != NEVER

    /** The melody repeats until it is stopped. */
    public val loops: Boolean get() = this == ALWAYS

    public companion object {
        /** A stored value that isn't a mode is off. */
        public fun fromStored(stored: String?): SnoreInterrupterMode =
            entries.firstOrNull { it.stored == stored } ?: NEVER
    }
}
