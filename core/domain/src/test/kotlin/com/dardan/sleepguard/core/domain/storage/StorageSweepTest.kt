package com.dardan.sleepguard.core.domain.storage

import com.dardan.sleepguard.core.domain.model.Night
import com.dardan.sleepguard.core.domain.model.NightEvent
import com.dardan.sleepguard.core.domain.model.NightId
import com.dardan.sleepguard.core.domain.model.SnoreIntensity
import java.time.Instant
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.seconds
import kotlin.time.toJavaDuration

/** SleepCore's `StorageSweepTests` (SleepGuardShared c20f796): the plan's nights, and files nothing refers to. */
class StorageSweepTest {
    private val now = Instant.ofEpochSecond(978_307_200L + 800_000_000L)

    private fun daysAgo(days: Int) = now.minus(days.days.toJavaDuration())

    @Test
    fun `leftovers are files no night or night in progress names`() {
        val saved = NightFiles(NightId.random(), daysAgo(1), listOf("a.m4a"))
        val inProgress = Night(
            start = now,
            end = now.plusSeconds(60),
            events = listOf(
                NightEvent(
                    start = now,
                    duration = 5.seconds,
                    intensity = SnoreIntensity.LIGHT,
                    clipFileName = "live.caf"
                )
            )
        )
        val all = listOf("a.m4a", "live.caf", "stray.caf") + RawRecording.fileNames(inProgress.id)

        val sweep = StorageSweep.make(
            listOf(saved),
            emptyMap(),
            all,
            inProgress,
            now,
            maxDays = null,
            maxMegabytes = null
        )

        assertEquals(listOf("stray.caf"), sweep.leftovers)
        assertTrue(sweep.plan.all.isEmpty())
    }

    @Test
    fun `the day limit takes old nights using their raw files too`() {
        val old = NightFiles(NightId.random(), daysAgo(40), listOf("old.m4a"))
        val recent = NightFiles(NightId.random(), daysAgo(1), emptyList())
        val sizes = mapOf("old.m4a" to 10L, RawRecording.audioFileName(old.id) to 1000L)

        val sweep = StorageSweep.make(
            listOf(old, recent),
            sizes,
            sizes.keys.toList(),
            inProgress = null,
            now = now,
            maxDays = 30,
            maxMegabytes = null
        )

        assertEquals(listOf(old.id), sweep.plan.dayLimited)
        assertTrue(sweep.leftovers.isEmpty())
    }
}
