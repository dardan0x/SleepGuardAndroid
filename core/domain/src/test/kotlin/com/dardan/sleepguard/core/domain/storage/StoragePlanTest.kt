package com.dardan.sleepguard.core.domain.storage

import com.dardan.sleepguard.core.domain.model.NightId
import java.time.Instant
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.hours
import kotlin.time.toJavaDuration

/** SleepCore's `StoragePlanTests` (SleepGuardShared c20f796): the storage limits keep the same nights in every app. */
class StoragePlanTest {
    private val now = Instant.ofEpochSecond(978_307_200L + 800_000_000L)
    private val megabyte = 1_024L * 1_024L

    private fun night(daysAgo: Double, megabytes: Long = 0, bytes: Long? = null) = StoragePlan.Night(
        NightId.random(),
        now.minus((daysAgo * 24).hours.toJavaDuration()),
        bytes ?: (megabytes * megabyte)
    )

    @Test
    fun `the day limit takes every older night`() {
        val old = night(daysAgo = 10.0, bytes = 4_000)
        val oldWithoutAudio = night(daysAgo = 9.0)
        val recent = night(daysAgo = 1.0, bytes = 1_000)

        val plan = StoragePlan.make(listOf(recent, old, oldWithoutAudio), now, maxDays = 7, maxMegabytes = null)

        assertEquals(listOf(old.id, oldWithoutAudio.id), plan.dayLimited)
        assertTrue(plan.sizeLimited.isEmpty())
    }

    @Test
    fun `the size limit takes the oldest until under the limit`() {
        val oldest = night(daysAgo = 3.0, megabytes = 2)
        val middle = night(daysAgo = 2.0, megabytes = 2)
        val newest = night(daysAgo = 1.0, megabytes = 2)

        val plan = StoragePlan.make(listOf(newest, middle, oldest), now, maxDays = null, maxMegabytes = 3)

        assertEquals(listOf(oldest.id, middle.id), plan.sizeLimited)
    }

    @Test
    fun `under the size limit nothing goes`() {
        val plan = StoragePlan.make(listOf(night(daysAgo = 1.0, megabytes = 2)), now, maxDays = null, maxMegabytes = 3)

        assertTrue(plan.isEmpty)
    }

    @Test
    fun `nights taken by the day limit don't count against the size`() {
        val old = night(daysAgo = 10.0, megabytes = 5)
        val recent = night(daysAgo = 1.0, megabytes = 2)

        val plan = StoragePlan.make(listOf(old, recent), now, maxDays = 7, maxMegabytes = 3)

        assertEquals(listOf(old.id), plan.dayLimited)
        assertTrue(plan.sizeLimited.isEmpty())
        assertEquals(listOf(old.id), plan.all)
    }

    @Test
    fun `no limits means nothing goes`() {
        val plan = StoragePlan.make(
            listOf(night(daysAgo = 100.0, megabytes = 900)),
            now,
            maxDays = null,
            maxMegabytes = null
        )

        assertTrue(plan.isEmpty)
    }

    @Test
    fun `a night without audio doesn't count towards the size`() {
        val empty = night(daysAgo = 3.0)
        val full = night(daysAgo = 2.0, megabytes = 4)

        val plan = StoragePlan.make(listOf(full, empty), now, maxDays = null, maxMegabytes = 1)

        assertEquals(listOf(empty.id, full.id), plan.sizeLimited)
    }
}
