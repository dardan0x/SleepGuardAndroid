package com.dardan.sleepguard.core.domain.rules

import com.dardan.sleepguard.core.domain.model.NightEvent
import com.dardan.sleepguard.core.domain.model.SnoreIntensity
import com.dardan.sleepguard.core.domain.model.SoundCategory
import com.dardan.sleepguard.core.testing.Sample
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.Parameterized

/** Ported from SleepCore's `NightEventListTests`: same inputs, same expectations. */
class NightEventListTest {
    private fun event(
        at: Int,
        duration: Duration = 60.seconds,
        category: SoundCategory = SoundCategory.SNORING,
        intensity: SnoreIntensity = SnoreIntensity.LIGHT
    ): NightEvent = Sample.event(at = at.seconds, duration = duration, intensity = intensity, category = category)

    @Test
    fun `snoring is one row per episode from its start, keyed by its longest event`() {
        val short = event(at = 0, duration = 30.seconds, intensity = SnoreIntensity.LIGHT)
        val long = event(at = 100, duration = 120.seconds, intensity = SnoreIntensity.EPIC) // same episode
        val rows = EventListRow.rows(Sample.night(events = listOf(short, long)))
        assertEquals(1, rows.size)
        val row = rows.single()
        assertEquals(long.id, row.id)
        assertEquals(short.start, row.start)
        assertEquals(150.seconds, row.duration)
        assertEquals(SnoreIntensity.EPIC, row.intensity)
    }

    @Test
    fun `other events are separate rows in time order under the filter`() {
        val talking = event(at = 3600, duration = 12.seconds, category = SoundCategory.SLEEP_TALKING)
        val cough = event(at = 600, duration = 4.seconds, category = SoundCategory.COUGHING)
        val snore = event(at = 7200)
        val night = Sample.night(events = listOf(talking, cough, snore))
        assertEquals(listOf(cough.id, talking.id, snore.id), EventListRow.rows(night).map { it.id })
        assertEquals(listOf(cough.id), EventListRow.rows(night, EventFilter.NOISE).map { it.id })
        assertEquals(listOf(snore.id), EventListRow.rows(night, EventFilter.SNORING).map { it.id })
        assertEquals(listOf(talking.id), EventListRow.rows(night, EventFilter.SLEEP_TALKING).map { it.id })
    }

    @Test
    fun `hidden micro-episodes have no row`() {
        assertTrue(EventListRow.rows(Sample.night(events = listOf(event(at = 0, duration = 2.seconds)))).isEmpty())
    }

    @Test
    fun `play plays a snoring row's episode and other events alone`() {
        val first = event(at = 0, duration = 30.seconds)
        val longest = event(at = 100, duration = 120.seconds)
        val talking = event(at = 3600, duration = 12.seconds, category = SoundCategory.SLEEP_TALKING)
        val night = Sample.night(events = listOf(first, longest, talking))
        val rows = EventListRow.rows(night)
        assertEquals(
            listOf(first.id, longest.id),
            rows.first { it.category == SoundCategory.SNORING }.playback(night.events).map { it.id }
        )
        assertEquals(
            listOf(talking.id),
            rows.first { it.category == SoundCategory.SLEEP_TALKING }.playback(night.events).map { it.id }
        )
    }

    /** SleepGuard's rule: all four as soon as a night has two kinds of event. */
    @Test
    fun `every filter is offered for more than one kind`() {
        assertTrue(EventFilter.options(listOf(event(at = 0), event(at = 600))).isEmpty())
        assertEquals(
            EventFilter.entries,
            EventFilter.options(listOf(event(at = 0), event(at = 600, category = SoundCategory.OTHER)))
        )
    }

    /** Without sleep-talking detection, sleep talking is neither a filter nor a kind. */
    @Test
    fun `sleep talking counts only when detected`() {
        val events = listOf(event(at = 0), event(at = 600, category = SoundCategory.SLEEP_TALKING))
        assertEquals(EventFilter.entries, EventFilter.options(events))
        assertTrue(EventFilter.options(events, includeSleepTalking = false).isEmpty())
        val threeKinds = events + event(at = 900, category = SoundCategory.NOISE)
        assertEquals(
            listOf(EventFilter.ALL, EventFilter.SNORING, EventFilter.NOISE),
            EventFilter.options(threeKinds, includeSleepTalking = false)
        )
    }
}

@RunWith(Parameterized::class)
class EventFilterMembershipTest(private val category: SoundCategory, private val filter: EventFilter) {
    @Test
    fun `a category belongs to its filter and to all`() {
        assertTrue(filter.includes(category))
        assertTrue(EventFilter.ALL.includes(category))
    }

    companion object {
        @JvmStatic
        @Parameterized.Parameters(name = "{0} in {1}")
        fun cases(): List<Array<Any>> = listOf(
            arrayOf(SoundCategory.SNORING, EventFilter.SNORING),
            arrayOf(SoundCategory.SLEEP_TALKING, EventFilter.SLEEP_TALKING),
            arrayOf(SoundCategory.NOISE, EventFilter.NOISE),
            arrayOf(SoundCategory.COUGHING, EventFilter.NOISE),
            arrayOf(SoundCategory.OTHER, EventFilter.NOISE)
        )
    }
}
