package com.dardan.sleepguard.core.domain.storage

import com.dardan.sleepguard.core.domain.model.NightId
import java.time.Instant
import kotlin.time.Duration.Companion.days
import kotlin.time.toJavaDuration

/**
 * Which nights lose their audio under the storage limits, SleepCore's `StoragePlan`: the
 * choice is made here, so both apps keep the same nights. Two rules, applied in order:
 * - **Days:** every night that started more than `maxDays` days before `now`.
 * - **Size:** of the nights left, the oldest first until the audio still kept fits in `maxMegabytes`.
 *
 * A chosen night may have no audio left (its files already gone): its references are still
 * cleared. The nights themselves stay: only their audio goes.
 */
public data class StoragePlan(
    /** Nights older than the day limit, oldest first. */
    val dayLimited: List<NightId> = emptyList(),
    /** Nights removed to get under the size limit, oldest first. */
    val sizeLimited: List<NightId> = emptyList()
) {
    /** A night as the rule sees it: when it started and how much audio it keeps. */
    public data class Night(val id: NightId, val start: Instant, val bytes: Long)

    /** Every night that loses its audio. */
    val all: List<NightId> get() = dayLimited + sizeLimited

    val isEmpty: Boolean get() = all.isEmpty()

    public companion object {
        private const val BYTES_PER_MEGABYTE = 1_024L * 1_024L

        /** `null` turns that limit off. */
        public fun make(nights: List<Night>, now: Instant, maxDays: Int?, maxMegabytes: Int?): StoragePlan {
            val sorted = nights.sortedBy { it.start }
            var kept = sorted
            var dayLimited = emptyList<NightId>()
            if (maxDays != null) {
                val cutoff = now.minus(maxDays.days.toJavaDuration())
                dayLimited = sorted.filter { it.start < cutoff }.map { it.id }
                kept = sorted.filter { it.start >= cutoff }
            }

            val sizeLimited = mutableListOf<NightId>()
            if (maxMegabytes != null) {
                val maxBytes = maxMegabytes * BYTES_PER_MEGABYTE
                var total = kept.sumOf { it.bytes }
                for (night in kept) {
                    if (total <= maxBytes) break
                    sizeLimited += night.id
                    total -= night.bytes
                }
            }
            return StoragePlan(dayLimited, sizeLimited)
        }
    }
}
