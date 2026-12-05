package com.dardan.sleepguard.core.domain.profile

import kotlin.math.pow

/** The card on Statistics that asks for the profile (SleepCore's `ProfilePrompt`). */
public object ProfilePrompt {
    private const val FULL_NIGHTS = 3
    private const val HALF = 0.5

    /**
     * After three full nights, while the profile is under half complete. Each dismissal halves
     * the chance it comes back (never zero), then a coin flip, as SleepGuard does. [roll] and
     * [coin] are drawn once per appearance, so the card doesn't flicker as the screen redraws.
     */
    public fun shouldShow(
        fullNights: Int,
        completion: Double,
        dismissCount: Int,
        roll: Double,
        coin: Boolean
    ): Boolean {
        if (fullNights < FULL_NIGHTS || completion >= HALF) return false
        return coin && roll < HALF.pow(dismissCount.coerceAtLeast(0))
    }
}
