package com.dardan.sleepguard.feature.history

import com.dardan.sleepguard.core.domain.model.NightId
import com.dardan.sleepguard.core.domain.rules.summary
import com.dardan.sleepguard.core.testing.Sample
import java.time.Instant
import java.time.YearMonth
import java.time.ZoneId
import java.time.ZoneOffset
import kotlin.test.assertEquals
import org.junit.Test

class HistoryItemTest {
    private fun night(id: String, start: String) =
        Sample.night(id = NightId(id), start = Instant.parse(start)).summary()

    @Test
    fun `a header before each month's nights, in the order given`() {
        val december = night("dec", "2026-12-02T23:00:00Z")
        val lateNovember = night("nov2", "2026-11-29T23:00:00Z")
        val earlyNovember = night("nov1", "2026-11-03T23:00:00Z")

        val items = historyItems(listOf(december, lateNovember, earlyNovember), ZoneOffset.UTC)

        assertEquals(
            listOf(
                HistoryItem.Month(YearMonth.of(2026, 12)),
                HistoryItem.Night(december),
                HistoryItem.Month(YearMonth.of(2026, 11)),
                HistoryItem.Night(lateNovember),
                HistoryItem.Night(earlyNovember)
            ),
            items
        )
    }

    @Test
    fun `a night's month is where it started, in the given zone`() {
        // 23:30 UTC on 30 November is already 1 December in Berlin.
        val night = night("n", "2026-11-30T23:30:00Z")

        assertEquals(
            HistoryItem.Month(YearMonth.of(2026, 12)),
            historyItems(listOf(night), ZoneId.of("Europe/Berlin")).first()
        )
        assertEquals(HistoryItem.Month(YearMonth.of(2026, 11)), historyItems(listOf(night), ZoneOffset.UTC).first())
    }

    @Test
    fun `no nights, no lines`() {
        assertEquals(emptyList(), historyItems(emptyList(), ZoneOffset.UTC))
    }
}
