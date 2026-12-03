package com.dardan.sleepguard.core.domain.rules

import kotlin.time.Duration
import kotlin.time.Duration.Companion.minutes

/**
 * When a stopped night is worth saving. A value the app passes in, so a debug
 * build can use a shorter minimum without the rule knowing about build types.
 */
public data class SaveRules(val minimumDuration: Duration) {
    public fun isLongEnough(duration: Duration): Boolean = duration >= minimumDuration

    public companion object {
        /** The shipped rule: 30 minutes. */
        public val Standard: SaveRules = SaveRules(minimumDuration = 30.minutes)
    }
}
