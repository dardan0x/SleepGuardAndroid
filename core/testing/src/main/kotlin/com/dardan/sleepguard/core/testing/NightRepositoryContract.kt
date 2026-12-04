package com.dardan.sleepguard.core.testing

import app.cash.turbine.test
import com.dardan.sleepguard.core.domain.model.NightId
import com.dardan.sleepguard.core.domain.model.RecordingGap
import com.dardan.sleepguard.core.domain.model.SleepStage
import com.dardan.sleepguard.core.domain.model.SleepStageSegment
import com.dardan.sleepguard.core.domain.port.NightNotFoundException
import com.dardan.sleepguard.core.domain.port.NightRepository
import com.dardan.sleepguard.core.domain.rules.summary
import com.dardan.sleepguard.core.domain.storage.NightFiles
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.time.Duration
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds
import kotlin.time.toJavaDuration
import kotlinx.coroutines.test.runTest
import org.junit.Test

/** Any score version: the contract stores it, the adapters' own tests read it back. */
private const val VERSION = "2-test"

/**
 * What every [NightRepository] promises. The fake and the Room adapter each
 * extend this class, so the fake can't drift from the real thing (testing-strategy.md).
 */
public abstract class NightRepositoryContract {
    protected abstract fun createRepository(): NightRepository

    private val early = Sample.night(
        id = NightId("early"),
        events = listOf(
            Sample.event(at = 7200.seconds, clipFileName = "b.m4a"),
            Sample.event(at = 600.seconds, clipFileName = "a.m4a")
        ),
        gaps = listOf(RecordingGap(startOffset = 3600.seconds, duration = 60.seconds)),
        stages = listOf(SleepStageSegment(SleepStage.DEEP, startOffset = Duration.ZERO, duration = 30.minutes))
    )
    private val late = Sample.night(id = NightId("late"), start = Sample.start.plus(24.hours.toJavaDuration()))

    @Test
    public fun `a saved night reads back whole, events in time order, gaps and stages included`(): Unit = runTest {
        val repository = createRepository()
        repository.save(early, early.summary(), VERSION)

        val read = repository.night(early.id)

        assertEquals(early.copy(events = early.events.sortedBy { it.start }), read)
    }

    @Test
    public fun `saving again replaces the night`(): Unit = runTest {
        val repository = createRepository()
        repository.save(early, early.summary(), VERSION)
        val shorter = early.copy(events = early.events.take(1))

        repository.save(shorter, shorter.summary(), VERSION)

        assertEquals(1, repository.night(early.id).events.size)
    }

    @Test
    public fun `summaries are newest first and follow every change`(): Unit = runTest {
        val repository = createRepository()
        repository.observeSummaries().test {
            assertEquals(emptyList(), awaitItem())
            repository.save(early, early.summary(), VERSION)
            assertEquals(listOf(early.id), awaitItem().map { it.id })
            repository.save(late, late.summary(), VERSION)
            assertEquals(listOf(late.id, early.id), awaitItem().map { it.id })
            repository.delete(listOf(late.id))
            assertEquals(listOf(early.id), awaitItem().map { it.id })
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    public fun `the stored summary is the one saved`(): Unit = runTest {
        val repository = createRepository()
        val summary = early.summary().copy(score = 42)
        repository.save(early, summary, VERSION)

        repository.observeSummaries().test {
            assertEquals(listOf(summary), awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    public fun `reading a missing night throws not found`(): Unit = runTest {
        val repository = createRepository()

        val error = assertFailsWith<NightNotFoundException> { repository.night(NightId("missing")) }

        assertEquals(NightId("missing"), error.id)
    }

    @Test
    public fun `deleting with a missing id deletes nothing`(): Unit = runTest {
        val repository = createRepository()
        repository.save(early, early.summary(), VERSION)

        assertFailsWith<NightNotFoundException> { repository.delete(listOf(early.id, NightId("missing"))) }

        assertEquals(early.id, repository.night(early.id).id)
    }

    @Test
    public fun `deleting removes every listed night`(): Unit = runTest {
        val repository = createRepository()
        repository.save(early, early.summary(), VERSION)
        repository.save(late, late.summary(), VERSION)

        repository.delete(listOf(early.id, late.id))

        assertFailsWith<NightNotFoundException> { repository.night(early.id) }
        assertFailsWith<NightNotFoundException> { repository.night(late.id) }
    }

    @Test
    public fun `night files are each night's start and clip names`(): Unit = runTest {
        val repository = createRepository()
        repository.save(early, early.summary(), VERSION)
        repository.save(late, late.summary(), VERSION)

        val files = repository.nightFiles().sortedBy { it.start }

        assertEquals(
            listOf(
                NightFiles(early.id, early.start, listOf("a.m4a", "b.m4a")),
                NightFiles(late.id, late.start, emptyList())
            ),
            files.map { it.copy(clipFileNames = it.clipFileNames.sorted()) }
        )
    }

    @Test
    public fun `clearing clips keeps the nights and their events, without clip names`(): Unit = runTest {
        val repository = createRepository()
        repository.save(early, early.summary(), VERSION)
        repository.save(late, late.summary(), VERSION)

        repository.clearClips(listOf(early.id, NightId("missing")))

        val cleared = repository.night(early.id)
        assertEquals(early.events.size, cleared.events.size)
        assertEquals(listOf(null, null), cleared.events.map { it.clipFileName })
        assertEquals(listOf(early.id, late.id).toSet(), repository.nightFiles().map { it.id }.toSet())
    }
}
