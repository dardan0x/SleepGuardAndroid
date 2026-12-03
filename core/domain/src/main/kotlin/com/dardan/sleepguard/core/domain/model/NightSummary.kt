package com.dardan.sleepguard.core.domain.model

import java.time.Instant
import kotlin.time.Duration
import kotlin.time.toKotlinDuration

/**
 * What a list row or a chart needs about a night, without its events. Computed
 * once when the night is saved and stored beside it, so lists never load events.
 */
public data class NightSummary(
    val id: NightId,
    val start: Instant,
    val end: Instant,
    /** 0…100. */
    val score: Int,
    /** Time counted as snoring, the score's input. */
    val snoringDuration: Duration,
    /** Displayable snoring episodes plus other events. */
    val eventCount: Int,
    /** The loudest intensity of any event; `null` when the night has none. */
    val loudestIntensity: SnoreIntensity? = null
) {
    val duration: Duration get() = java.time.Duration.between(start, end).toKotlinDuration()

    /** Snoring time over the night's length, 0…1; 0 for a night with no length. */
    val snoringShare: Double
        get() = if (duration.isPositive()) snoringDuration / duration else 0.0

    /** Over 15 % loud, over 5 % light, otherwise quiet. */
    val snoringLevel: SnoreIntensity
        get() = when {
            snoringShare > LOUD_SHARE -> SnoreIntensity.LOUD
            snoringShare > LIGHT_SHARE -> SnoreIntensity.LIGHT
            else -> SnoreIntensity.QUIET
        }

    private companion object {
        const val LOUD_SHARE = 0.15
        const val LIGHT_SHARE = 0.05
    }
}
