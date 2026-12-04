package com.dardan.sleepguard.feature.nightdetail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dardan.sleepguard.core.domain.common.suspendRunCatching
import com.dardan.sleepguard.core.domain.model.NightId
import com.dardan.sleepguard.core.domain.model.SoundCategory
import com.dardan.sleepguard.core.domain.port.NightNotFoundException
import com.dardan.sleepguard.core.domain.rules.EventFilter
import com.dardan.sleepguard.core.domain.rules.EventListRow
import com.dardan.sleepguard.core.domain.rules.SleepScoreConfig
import com.dardan.sleepguard.core.domain.usecase.AddHealthStagesUseCase
import com.dardan.sleepguard.core.domain.usecase.LoadNightDetailUseCase
import com.dardan.sleepguard.core.domain.usecase.NightDetail
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * One night, loaded once when the screen opens; `retry` loads it again after a failure. Once
 * shown, a night without stages asks the health store for a wearable's, and is shown again,
 * rescored, when some were added.
 */
public class NightDetailViewModel(
    private val nightId: NightId,
    private val loadNightDetail: LoadNightDetailUseCase,
    private val addHealthStages: AddHealthStagesUseCase,
    /** The score's, so the stage targets and penalty shown are the ones applied. */
    private val scoreConfig: SleepScoreConfig = SleepScoreConfig.Default
) : ViewModel() {
    private val state = MutableStateFlow<NightDetailUiState>(NightDetailUiState.Loading)
    public val uiState: StateFlow<NightDetailUiState> = state.asStateFlow()

    private var detail: NightDetail? = null
    private var loading: Job? = null

    init {
        load()
    }

    public fun retry() {
        load()
    }

    public fun onFilterSelected(filter: EventFilter) {
        detail?.let { state.value = loaded(it, filter) }
    }

    private fun show(loadedDetail: NightDetail, filter: EventFilter) {
        detail = loadedDetail
        state.value = loaded(loadedDetail, filter)
    }

    private fun load() {
        loading?.cancel()
        state.value = NightDetailUiState.Loading
        loading = viewModelScope.launch {
            val loadedDetail = suspendRunCatching { loadNightDetail(nightId) }.getOrElse { failure ->
                state.value = if (failure is NightNotFoundException) {
                    NightDetailUiState.NotFound
                } else {
                    NightDetailUiState.Error
                }
                return@launch
            }
            show(loadedDetail, EventFilter.ALL)
            // A failure here leaves the night on screen as loaded, without stages, as on iOS; the
            // next time it opens it asks again. Nothing the user can act on, so no error state.
            if (suspendRunCatching { addHealthStages(loadedDetail.night) }.getOrDefault(false)) {
                suspendRunCatching { loadNightDetail(nightId) }.onSuccess { show(it, currentFilter()) }
            }
        }
    }

    private fun currentFilter(): EventFilter = (state.value as? NightDetailUiState.Loaded)?.filter ?: EventFilter.ALL

    private fun loaded(detail: NightDetail, filter: EventFilter) = NightDetailUiState.Loaded(
        summary = detail.summary,
        duration = detail.night.duration,
        disturbances = detail.night.events.count { it.category != SoundCategory.SNORING },
        filters = EventFilter.options(detail.night.events),
        filter = filter,
        rows = EventListRow.rows(detail.night, filter),
        stages = sleepStagesCard(detail.night.sleepStages, detail.night.start, detail.night.duration, scoreConfig)
    )
}
