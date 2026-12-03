package com.dardan.sleepguard.core.domain.rules

import com.dardan.sleepguard.core.domain.model.NightSummary
import java.time.ZoneId

/**
 * "This week vs last week": the average score of the 7 most recent recorded days
 * minus that of the up to 7 recorded days before them. Days, not calendar weeks:
 * days without a recording are skipped. Ported from SleepCore's `ScoreTrend`.
 */
public data class ScoreTrend(
    /** Never 0. */
    val diff: Int
) {
    val isPositive: Boolean get() = diff > 0

    public companion object {
        private const val WEEK = 7

        /** `null` with fewer than 8 recorded days, or when both weeks score the same. */
        public fun weekOverWeek(nights: List<NightSummary>, zone: ZoneId): ScoreTrend? {
            val newestFirst = NightDay.days(nights, zone).asReversed().map { it.averageScore }
            if (newestFirst.size <= WEEK) return null
            val current = newestFirst.take(WEEK)
            val previous = newestFirst.drop(WEEK).take(WEEK)
            val diff = current.sum() / current.size - previous.sum() / previous.size
            return if (diff == 0) null else ScoreTrend(diff)
        }
    }
}
