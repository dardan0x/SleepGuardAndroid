package com.dardan.sleepguard.core.domain.rules

import com.dardan.sleepguard.core.domain.model.NightSummary
import com.dardan.sleepguard.core.domain.model.SnoreIntensity
import java.time.LocalDate
import java.time.ZoneId
import kotlin.time.Duration

/**
 * The nights that started on one day, added up. Several recordings on one night
 * (a nap, a restart) count as one day. Ported from SleepCore's `NightDay`.
 */
public data class NightDay(
    val date: LocalDate,
    /** In the order they were given; the first is the one a row opens. */
    val nights: List<NightSummary>
) {
    val averageScore: Int get() = nights.sumOf { it.score } / nights.size.coerceAtLeast(1)

    /** Total snoring, in whole minutes. */
    val snoringMinutes: Int
        get() = nights.fold(Duration.ZERO) { total, night -> total + night.snoringDuration }.inWholeMinutes.toInt()

    val eventCount: Int get() = nights.sumOf { it.eventCount }

    val duration: Duration get() = nights.fold(Duration.ZERO) { total, night -> total + night.duration }

    /** The loudest night's intensity; [SnoreIntensity.QUIET] when no night has events. */
    val loudestIntensity: SnoreIntensity
        get() = nights.mapNotNull { it.loudestIntensity }.maxOrNull() ?: SnoreIntensity.QUIET

    public companion object {
        /** Every recorded day, oldest first; a night belongs to the day it started in [zone]. */
        public fun days(nights: List<NightSummary>, zone: ZoneId): List<NightDay> = nights
            .groupBy { it.start.atZone(zone).toLocalDate() }
            .map { (date, dayNights) -> NightDay(date, dayNights) }
            .sortedBy { it.date }
    }
}

/** A run of recorded days (the last 7 nights), added up. Ported from SleepCore's `NightDayStats`. */
public data class NightDayStats(val days: List<NightDay>) {
    /** Mean of the days' average scores; 0 without days. */
    val averageScore: Int get() = if (days.isEmpty()) 0 else days.sumOf { it.averageScore } / days.size

    /** Mean of the days' snoring minutes; 0 without days. */
    val averageSnoringMinutes: Int get() = if (days.isEmpty()) 0 else days.sumOf { it.snoringMinutes } / days.size

    val eventCount: Int get() = days.sumOf { it.eventCount }

    /** The day with the highest average score (the last one on a tie). */
    val best: NightDay? get() = days.asReversed().maxByOrNull { it.averageScore }

    /** The day with the lowest average score (the first one on a tie). */
    val worst: NightDay? get() = days.minByOrNull { it.averageScore }

    public companion object {
        /** The most recent [count] recorded days, oldest first. */
        public fun recent(nights: List<NightSummary>, zone: ZoneId, count: Int = 7): NightDayStats =
            NightDayStats(NightDay.days(nights, zone).takeLast(count))
    }
}
