package com.dardan.sleepguard.feature.history

import com.dardan.sleepguard.core.domain.model.NightId
import com.dardan.sleepguard.core.domain.rules.summary
import com.dardan.sleepguard.core.domain.usecase.DeleteNightsUseCase
import com.dardan.sleepguard.core.testing.FakeClipFileStore
import com.dardan.sleepguard.core.testing.FakeNightRepository
import com.dardan.sleepguard.core.testing.MainDispatcherRule
import com.dardan.sleepguard.core.testing.Sample
import java.io.IOException
import kotlin.test.assertEquals
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.seconds
import kotlin.time.toJavaDuration
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class HistoryViewModelTest {
    @get:Rule
    val main = MainDispatcherRule()

    private val early = Sample.night(
        id = NightId("early"),
        events = listOf(Sample.event(at = 60.seconds, clipFileName = "a.m4a"))
    )
    private val late = Sample.night(id = NightId("late"), start = Sample.start.plus(24.hours.toJavaDuration()))
    private val nights = FakeNightRepository(listOf(early, late))
    private val clips = FakeClipFileStore()

    // Lazy: built inside the test, after the rule has replaced Dispatchers.Main.
    private val viewModel by lazy { HistoryViewModel(nights, DeleteNightsUseCase(nights, clips)) }

    /** Collects the state for the test's length, as the screen would. */
    private fun TestScope.observe() = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
        viewModel.uiState.collect {}
    }

    @Test
    fun `starts loading`() {
        assertEquals(HistoryUiState(HistoryUiState.Content.Loading), viewModel.uiState.value)
    }

    @Test
    fun `lists nights newest first`() = runTest {
        observe()

        assertEquals(
            HistoryUiState.Content.Loaded(listOf(late.summary(), early.summary())),
            viewModel.uiState.value.content
        )
    }

    @Test
    fun `is empty when no night is stored`() = runTest {
        val empty = FakeNightRepository()
        val viewModel = HistoryViewModel(empty, DeleteNightsUseCase(empty, clips))
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }

        assertEquals(HistoryUiState.Content.Empty, viewModel.uiState.value.content)
    }

    @Test
    fun `asking to delete shows the confirmation, and dismissing hides it`() = runTest {
        observe()

        viewModel.onDeleteRequested(early.summary())
        assertEquals(HistoryAlert.ConfirmDelete(early.summary()), viewModel.uiState.value.alert)

        viewModel.onAlertDismissed()
        assertEquals(null, viewModel.uiState.value.alert)
    }

    @Test
    fun `confirming deletes the night and its clips, and the list follows`() = runTest {
        observe()
        viewModel.onDeleteRequested(early.summary())

        viewModel.onDeleteConfirmed(early.summary())

        assertEquals(HistoryUiState(HistoryUiState.Content.Loaded(listOf(late.summary()))), viewModel.uiState.value)
        assertEquals(listOf("a.m4a"), clips.removed)
    }

    @Test
    fun `a failed delete is an alert and the night stays`() = runTest {
        observe()
        nights.failure = IOException("disk")

        viewModel.onDeleteConfirmed(early.summary())

        assertEquals(HistoryAlert.DeleteFailed, viewModel.uiState.value.alert)
        assertEquals(
            HistoryUiState.Content.Loaded(listOf(late.summary(), early.summary())),
            viewModel.uiState.value.content
        )
    }
}
