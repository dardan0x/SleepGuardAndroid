package com.dardan.sleepguard.core.domain.usecase

import com.dardan.sleepguard.core.domain.model.SleepStage
import com.dardan.sleepguard.core.domain.model.SleepStageSegment
import com.dardan.sleepguard.core.domain.rules.summary
import com.dardan.sleepguard.core.domain.settings.SleepPreferences
import com.dardan.sleepguard.core.testing.FakeHealthStore
import com.dardan.sleepguard.core.testing.FakeNightRepository
import com.dardan.sleepguard.core.testing.FakePreferencesStore
import com.dardan.sleepguard.core.testing.Sample
import java.io.IOException
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.hours
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Test

class AddHealthStagesUseCaseTest {
    private val night = Sample.night(hours = 8.0)
    private val nights = FakeNightRepository(listOf(night))
    private val tracking = FakePreferencesStore(SleepPreferences(enhancedSleepTracking = true))

    /** A restless night: 1 h deep, 1 h REM, 4 h light, 2 h awake, so the score loses points. */
    private val health = FakeHealthStore().apply {
        stages = listOf(
            SleepStageSegment(SleepStage.LIGHT, 0.hours, 4.hours),
            SleepStageSegment(SleepStage.DEEP, 4.hours, 1.hours),
            SleepStageSegment(SleepStage.REM, 5.hours, 1.hours),
            SleepStageSegment(SleepStage.AWAKE, 6.hours, 2.hours)
        )
    }

    @Test
    fun `a night without stages gets the health store's, and is saved rescored`() = runTest {
        val added = AddHealthStagesUseCase(nights, tracking, health)(night)

        assertTrue(added)
        val saved = nights.night(night.id)
        assertEquals(health.stages, saved.sleepStages)
        val summary = nights.observeSummaries().first().single()
        assertEquals(saved.summary(), summary)
        assertNotEquals(night.summary().score, summary.score)
    }

    @Test
    fun `nothing is read with enhanced tracking off, without a store, or for a night with stages`() = runTest {
        val off = FakePreferencesStore(SleepPreferences(enhancedSleepTracking = false))
        val staged = night.copy(sleepStages = health.stages.take(1))

        assertFalse(AddHealthStagesUseCase(nights, off, health)(night))
        assertFalse(AddHealthStagesUseCase(nights, tracking, health = null)(night))
        assertFalse(AddHealthStagesUseCase(nights, tracking, health)(staged))
        assertEquals(0, health.stageReads)
        assertEquals(emptyList(), nights.night(night.id).sleepStages)
    }

    @Test
    fun `no stages in the store saves nothing, and the next open asks again`() = runTest {
        health.stages = emptyList()
        val add = AddHealthStagesUseCase(nights, tracking, health)

        assertFalse(add(night))
        assertFalse(add(night))
        assertEquals(2, health.stageReads)
        assertEquals(night, nights.night(night.id))
    }

    @Test
    fun `a store that can't be reached throws and leaves the night as it was`() = runTest {
        health.failure = IOException("Health Connect is gone")

        assertFailsWith<IOException> { AddHealthStagesUseCase(nights, tracking, health)(night) }
        assertEquals(night, nights.night(night.id))
    }
}
