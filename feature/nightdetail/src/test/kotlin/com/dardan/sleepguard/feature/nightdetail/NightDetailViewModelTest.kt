package com.dardan.sleepguard.feature.nightdetail

import com.dardan.sleepguard.core.domain.model.NightId
import com.dardan.sleepguard.core.domain.model.SleepStage
import com.dardan.sleepguard.core.domain.model.SleepStageSegment
import com.dardan.sleepguard.core.domain.model.SoundCategory
import com.dardan.sleepguard.core.domain.rules.EventFilter
import com.dardan.sleepguard.core.domain.rules.EventListRow
import com.dardan.sleepguard.core.domain.rules.SleepScoreConfig
import com.dardan.sleepguard.core.domain.rules.summary
import com.dardan.sleepguard.core.domain.settings.SleepPreferences
import com.dardan.sleepguard.core.domain.usecase.AddHealthStagesUseCase
import com.dardan.sleepguard.core.domain.usecase.LoadNightDetailUseCase
import com.dardan.sleepguard.core.testing.FakeHealthStore
import com.dardan.sleepguard.core.testing.FakeNightRepository
import com.dardan.sleepguard.core.testing.FakePreferencesStore
import com.dardan.sleepguard.core.testing.MainDispatcherRule
import com.dardan.sleepguard.core.testing.Sample
import java.io.IOException
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.seconds
import org.junit.Rule
import org.junit.Test

class NightDetailViewModelTest {
    @get:Rule
    val main = MainDispatcherRule()

    private val snore = Sample.event(at = 600.seconds)
    private val talking = Sample.event(at = 3600.seconds, duration = 12.seconds, category = SoundCategory.SLEEP_TALKING)
    private val night = Sample.night(id = NightId("n"), events = listOf(talking, snore))
    private val nights = FakeNightRepository(listOf(night))

    private val stages = listOf(
        SleepStageSegment(SleepStage.LIGHT, 0.hours, 5.hours),
        SleepStageSegment(SleepStage.DEEP, 5.hours, 1.hours),
        SleepStageSegment(SleepStage.AWAKE, 6.hours, 2.hours)
    )
    private val health = FakeHealthStore().apply { stages = this@NightDetailViewModelTest.stages }
    private val tracking = FakePreferencesStore(SleepPreferences(enhancedSleepTracking = false))

    private fun viewModel(id: NightId = night.id) =
        NightDetailViewModel(id, LoadNightDetailUseCase(nights), AddHealthStagesUseCase(nights, tracking, health))

    @Test
    fun `loads the night with its stats and every event`() {
        assertEquals(
            NightDetailUiState.Loaded(
                summary = night.summary(),
                duration = 8.hours,
                disturbances = 1,
                filters = EventFilter.entries,
                filter = EventFilter.ALL,
                rows = EventListRow.rows(night)
            ),
            viewModel().uiState.value
        )
    }

    @Test
    fun `a filter narrows the rows`() {
        val viewModel = viewModel()

        viewModel.onFilterSelected(EventFilter.SLEEP_TALKING)

        val state = viewModel.uiState.value as NightDetailUiState.Loaded
        assertEquals(EventFilter.SLEEP_TALKING, state.filter)
        assertEquals(listOf(talking.id), state.rows.map { it.id })
    }

    @Test
    fun `a night that isn't stored is not found`() {
        assertEquals(NightDetailUiState.NotFound, viewModel(NightId("missing")).uiState.value)
    }

    @Test
    fun `a failure is an error, and retry loads again`() {
        nights.failure = IOException("disk")
        val viewModel = viewModel()
        assertEquals(NightDetailUiState.Error, viewModel.uiState.value)

        viewModel.retry()

        assertEquals(night.summary(), (viewModel.uiState.value as NightDetailUiState.Loaded).summary)
    }

    @Test
    fun `a night without stages shows no card, and with tracking off nothing is asked`() {
        assertNull((viewModel().uiState.value as NightDetailUiState.Loaded).stages)
        assertEquals(0, health.stageReads)
    }

    @Test
    fun `stages found in the health store show on the card, and the night is shown rescored`() {
        tracking.current.value = SleepPreferences(enhancedSleepTracking = true)
        val viewModel = viewModel()

        val state = viewModel.uiState.value as NightDetailUiState.Loaded
        val staged = night.copy(sleepStages = stages)
        assertEquals(staged.summary(), state.summary)
        assertNotEquals(night.summary().score, state.summary.score)
        assertEquals(
            sleepStagesCard(stages, night.start, night.duration, SleepScoreConfig.Default),
            assertNotNull(state.stages)
        )
    }

    @Test
    fun `a health store that fails leaves the night shown, without stages`() {
        tracking.current.value = SleepPreferences(enhancedSleepTracking = true)
        health.failure = IOException("Health Connect is gone")

        val state = viewModel().uiState.value as NightDetailUiState.Loaded

        assertEquals(night.summary(), state.summary)
        assertNull(state.stages)
    }
}
