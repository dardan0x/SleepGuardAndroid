package com.dardan.sleepguard.feature.nightdetail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dardan.sleepguard.core.domain.common.suspendRunCatching
import com.dardan.sleepguard.core.domain.model.NightId
import com.dardan.sleepguard.core.domain.model.SoundCategory
import com.dardan.sleepguard.core.domain.port.NightNotFoundException
import com.dardan.sleepguard.core.domain.rules.EventFilter
import com.dardan.sleepguard.core.domain.rules.EventListRow
import com.dardan.sleepguard.core.domain.usecase.LoadNightDetailUseCase
import com.dardan.sleepguard.core.domain.usecase.NightDetail
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** One night, loaded once when the screen opens; `retry` loads it again after a failure. */
public class NightDetailViewModel(private val nightId: NightId, private val loadNightDetail: LoadNightDetailUseCase) :
    ViewModel() {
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

    private fun load() {
        loading?.cancel()
        state.value = NightDetailUiState.Loading
        loading = viewModelScope.launch {
            suspendRunCatching { loadNightDetail(nightId) }
                .onSuccess { loadedDetail ->
                    detail = loadedDetail
                    state.value = loaded(loadedDetail, EventFilter.ALL)
                }
                .onFailure { failure ->
                    state.value = if (failure is NightNotFoundException) {
                        NightDetailUiState.NotFound
                    } else {
                        NightDetailUiState.Error
                    }
                }
        }
    }

    private fun loaded(detail: NightDetail, filter: EventFilter) = NightDetailUiState.Loaded(
        summary = detail.summary,
        duration = detail.night.duration,
        disturbances = detail.night.events.count { it.category != SoundCategory.SNORING },
        filters = EventFilter.options(detail.night.events),
        filter = filter,
        rows = EventListRow.rows(detail.night, filter)
    )
}
