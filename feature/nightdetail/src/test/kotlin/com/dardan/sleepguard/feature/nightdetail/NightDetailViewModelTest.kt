package com.dardan.sleepguard.feature.nightdetail

import com.dardan.sleepguard.core.domain.model.NightId
import com.dardan.sleepguard.core.domain.model.SoundCategory
import com.dardan.sleepguard.core.domain.rules.EventFilter
import com.dardan.sleepguard.core.domain.rules.EventListRow
import com.dardan.sleepguard.core.domain.rules.summary
import com.dardan.sleepguard.core.domain.usecase.LoadNightDetailUseCase
import com.dardan.sleepguard.core.testing.FakeNightRepository
import com.dardan.sleepguard.core.testing.MainDispatcherRule
import com.dardan.sleepguard.core.testing.Sample
import java.io.IOException
import kotlin.test.assertEquals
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

    private fun viewModel(id: NightId = night.id) = NightDetailViewModel(id, LoadNightDetailUseCase(nights))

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
}
