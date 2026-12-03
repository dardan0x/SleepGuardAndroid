package com.dardan.sleepguard.feature.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dardan.sleepguard.core.domain.common.suspendRunCatching
import com.dardan.sleepguard.core.domain.model.NightSummary
import com.dardan.sleepguard.core.domain.port.NightRepository
import com.dardan.sleepguard.core.domain.usecase.DeleteNightsUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * The list of nights, live: every save or delete shows without a reload. Deleting
 * asks first; a failed delete is an alert, and the night stays listed.
 */
public class HistoryViewModel(
    // A plain read: the port itself (domain-layer.md).
    nights: NightRepository,
    // Records and clips: two ports, so a use case.
    private val deleteNights: DeleteNightsUseCase
) : ViewModel() {
    private val alert = MutableStateFlow<HistoryAlert?>(null)

    public val uiState: StateFlow<HistoryUiState> =
        combine(nights.observeSummaries(), alert) { list, alert ->
            val content = if (list.isEmpty()) HistoryUiState.Content.Empty else HistoryUiState.Content.Loaded(list)
            HistoryUiState(content, alert)
        }.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(KEEP_ALIVE_MS),
            HistoryUiState(HistoryUiState.Content.Loading)
        )

    public fun onDeleteRequested(night: NightSummary) {
        alert.value = HistoryAlert.ConfirmDelete(night)
    }

    public fun onAlertDismissed() {
        alert.value = null
    }

    public fun onDeleteConfirmed(night: NightSummary) {
        alert.value = null
        viewModelScope.launch {
            suspendRunCatching { deleteNights(listOf(night.id)) }
                .onFailure { alert.value = HistoryAlert.DeleteFailed }
        }
    }

    private companion object {
        /** Keeps the list observed across a configuration change (presentation-layer.md). */
        const val KEEP_ALIVE_MS = 5_000L
    }
}
