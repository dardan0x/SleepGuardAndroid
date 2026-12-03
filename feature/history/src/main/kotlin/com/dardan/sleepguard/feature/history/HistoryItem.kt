package com.dardan.sleepguard.feature.history

import com.dardan.sleepguard.core.domain.model.NightSummary
import java.time.YearMonth
import java.time.ZoneId

/** One line of the History list: a month's header, or a night. */
internal sealed interface HistoryItem {
    /** Stable across updates, for the list's keys. */
    val key: String

    data class Month(val month: YearMonth) : HistoryItem {
        override val key: String get() = "month-$month"
    }

    data class Night(val summary: NightSummary) : HistoryItem {
        override val key: String get() = summary.id.value
    }
}

/**
 * The list's lines: nights in the order given (newest first), under a header
 * for each month they start in, in [zone].
 */
internal fun historyItems(nights: List<NightSummary>, zone: ZoneId): List<HistoryItem> = buildList {
    var month: YearMonth? = null
    for (night in nights) {
        val nightMonth = YearMonth.from(night.start.atZone(zone))
        if (nightMonth != month) {
            add(HistoryItem.Month(nightMonth))
            month = nightMonth
        }
        add(HistoryItem.Night(night))
    }
}
