package com.dardan.sleepguard.core.domain.rules

import com.dardan.sleepguard.core.domain.model.NightSummary
import java.time.Instant
import java.time.ZoneId

/**
 * The nights of the last week or month (Trends), each night on its own. Ported
 * from SleepCore's `NightPeriod`.
 */
public data class NightPeriod(
    /** Oldest first. */
    val nights: List<NightSummary>
) {
    /** 0 without nights. */
    val averageScore: Int get() = if (nights.isEmpty()) 0 else nights.sumOf { it.score } / nights.size

    /** Each night's snoring in whole minutes, averaged; 0 without nights. */
    val averageSnoringMinutes: Int
        get() = if (nights.isEmpty()) 0 else nights.sumOf { it.snoringDuration.inWholeMinutes.toInt() } / nights.size

    /** 0 without nights. */
    val bestScore: Int get() = nights.maxOfOrNull { it.score } ?: 0

    /** 0 without nights. */
    val worstScore: Int get() = nights.minOfOrNull { it.score } ?: 0

    val eventCount: Int get() = nights.sumOf { it.eventCount }

    public companion object {
        /** Nights that started within [days] days before [now] (calendar days in [zone]). */
        public fun lastDays(days: Int, nights: List<NightSummary>, now: Instant, zone: ZoneId): NightPeriod {
            val cutoff = now.atZone(zone).minusDays(days.toLong()).toInstant()
            return NightPeriod(nights.filter { it.start >= cutoff }.sortedBy { it.start })
        }
    }
}
