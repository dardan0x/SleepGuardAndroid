package com.dardan.sleepguard.core.domain.usecase

import com.dardan.sleepguard.core.domain.model.NightId
import com.dardan.sleepguard.core.domain.port.NightNotFoundException
import com.dardan.sleepguard.core.domain.rules.SaveRules
import com.dardan.sleepguard.core.domain.rules.SleepScore
import com.dardan.sleepguard.core.domain.rules.SleepScoreConfig
import com.dardan.sleepguard.core.domain.rules.summary
import com.dardan.sleepguard.core.testing.FakeClipFileStore
import com.dardan.sleepguard.core.testing.FakeNightRepository
import com.dardan.sleepguard.core.testing.FakeRecordingCheckpointStore
import com.dardan.sleepguard.core.testing.Sample
import java.io.IOException
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Test

class DeleteNightsUseCaseTest {
    private val withClips = Sample.night(
        events = listOf(
            Sample.event(0.seconds, clipFileName = "a.m4a"),
            Sample.event(900.seconds, clipFileName = "b.m4a")
        )
    )
    private val nights = FakeNightRepository(listOf(withClips))
    private val clips = FakeClipFileStore()
    private val deleteNights = DeleteNightsUseCase(nights, clips)

    @Test
    fun `deletes the records, then their clips`() = runTest {
        deleteNights(listOf(withClips.id))

        assertEquals(listOf(listOf(withClips.id)), nights.deletedIds)
        assertEquals(setOf("a.m4a", "b.m4a"), clips.removed.toSet())
    }

    @Test
    fun `a failed delete keeps every clip`() = runTest {
        assertFailsWith<NightNotFoundException> { deleteNights(listOf(withClips.id, NightId("missing"))) }

        assertEquals(emptyList(), clips.removed)
        assertEquals(withClips.id, nights.night(withClips.id).id)
    }
}

class LoadNightDetailUseCaseTest {
    @Test
    fun `computes the summary and episodes from the stored night`() = runTest {
        val stored = Sample.night(events = listOf(Sample.event(0.seconds), Sample.event(5000.seconds)))
        val load = LoadNightDetailUseCase(FakeNightRepository(listOf(stored)))

        val detail = load(stored.id)

        assertEquals(stored.summary(), detail.summary)
        assertEquals(2, detail.episodes.size)
    }

    @Test
    fun `a missing night is reported as not found`() = runTest {
        val load = LoadNightDetailUseCase(FakeNightRepository())

        assertFailsWith<NightNotFoundException> { load(NightId("missing")) }
    }

    @Test
    fun `a storage failure propagates unchanged`() = runTest {
        val stored = Sample.night()
        val nights = FakeNightRepository(listOf(stored)).apply { failure = IOException("disk") }

        assertFailsWith<IOException> { LoadNightDetailUseCase(nights)(stored.id) }
    }
}

class CommitNightUseCaseTest {
    private val checkpoints = FakeRecordingCheckpointStore(Sample.night())

    @Test
    fun `a night shorter than the save rule is refused, not stored, and keeps its checkpoint`() = runTest {
        val nights = FakeNightRepository()
        val commit = CommitNightUseCase(nights, checkpoints, SaveRules(minimumDuration = 30.minutes))

        val result = commit(Sample.night(hours = 0.25))

        assertEquals(CommitNightUseCase.Result.TOO_SHORT, result)
        assertEquals(emptyList(), nights.observeSummaries().first())
        assertEquals(0, checkpoints.clears)
    }

    @Test
    fun `a saved night is stored with its computed summary and score version, then its checkpoint is cleared`() =
        runTest {
            val nights = FakeNightRepository()
            val recorded = Sample.night(events = listOf(Sample.event(0.seconds)))

            val result = CommitNightUseCase(nights, checkpoints)(recorded)

            assertEquals(CommitNightUseCase.Result.SAVED, result)
            assertEquals(listOf(recorded.summary()), nights.observeSummaries().first())
            assertEquals(SleepScore.cacheVersion(SleepScoreConfig.Default), nights.scoreVersions[recorded.id])
            assertNull(checkpoints.night)
        }

    @Test
    fun `a failed save keeps the checkpoint`() = runTest {
        val nights = FakeNightRepository().apply { failure = IOException("disk") }

        assertFailsWith<IOException> { CommitNightUseCase(nights, checkpoints)(Sample.night()) }
        assertEquals(0, checkpoints.clears)
    }
}
