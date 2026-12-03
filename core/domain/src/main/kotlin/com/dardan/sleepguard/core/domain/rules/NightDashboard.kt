package com.dardan.sleepguard.core.domain.rules

import com.dardan.sleepguard.core.domain.model.NightSummary
import com.dardan.sleepguard.core.domain.model.SnoreIntensity
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

/**
 * What the Statistics dashboard shows. Pure: callers pass the nights, `now` and
 * the zone. Ported from SleepCore's `NightDashboard`.
 */
public data class NightDashboard(
    /** The most recent night by start. */
    val latest: NightSummary,
    /** Mean score of every night that started on the same day as [latest]. */
    val dayScore: Int,
    val dayNightCount: Int,
    /** Up to 7 most recent nights, newest first. */
    val recent: List<NightSummary>,
    /**
     * [latest] started yesterday relative to `now` (by start, not end: a bedtime
     * after midnight reads as "last time" the same morning).
     */
    val isLastNight: Boolean
) {
    /** One day of the week strip. */
    public data class WeekDay(
        val date: LocalDate,
        val isToday: Boolean,
        /** `null` when no recent night started that day. */
        val snoringLevel: SnoreIntensity?
    )

    /**
     * The week strip: the 7 days ending today, each with the snoring level of the
     * first recent night that started that day.
     */
    public fun week(now: Instant, zone: ZoneId): List<WeekDay> {
        val today = now.atZone(zone).toLocalDate()
        return (0 until WEEK).map { offset ->
            val date = today.minusDays((WEEK - 1 - offset).toLong())
            val night = recent.firstOrNull { it.start.atZone(zone).toLocalDate() == date }
            WeekDay(date, isToday = offset == WEEK - 1, snoringLevel = night?.snoringLevel)
        }
    }

    public companion object {
        private const val WEEK = 7

        /** `null` when there are no nights. [nights] may be in any order. */
        public fun make(nights: List<NightSummary>, now: Instant, zone: ZoneId): NightDashboard? {
            val newestFirst = nights.sortedByDescending { it.start }
            val latest = newestFirst.firstOrNull() ?: return null
            val latestDay = latest.start.atZone(zone).toLocalDate()
            val sameDay = newestFirst.filter { it.start.atZone(zone).toLocalDate() == latestDay }
            return NightDashboard(
                latest = latest,
                dayScore = sameDay.sumOf { it.score } / sameDay.size,
                dayNightCount = sameDay.size,
                recent = newestFirst.take(WEEK),
                isLastNight = latestDay == now.atZone(zone).toLocalDate().minusDays(1)
            )
        }
    }
}
