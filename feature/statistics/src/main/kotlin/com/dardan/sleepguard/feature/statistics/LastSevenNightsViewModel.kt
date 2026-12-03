package com.dardan.sleepguard.feature.statistics

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dardan.sleepguard.core.domain.port.NightRepository
import com.dardan.sleepguard.core.domain.rules.NightDayStats
import com.dardan.sleepguard.core.domain.rules.ScoreTrend
import java.time.ZoneId
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

/** Last 7 Nights, live: the 7 most recent recorded days and the trend against the 7 before. */
public class LastSevenNightsViewModel(nights: NightRepository, zone: ZoneId) : ViewModel() {
    public val uiState: StateFlow<LastSevenNightsUiState> = nights.observeSummaries()
        .map { list ->
            LastSevenNightsUiState.Loaded(NightDayStats.recent(list, zone), ScoreTrend.weekOverWeek(list, zone))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(KEEP_ALIVE_MS), LastSevenNightsUiState.Loading)
}

/** Last 7 Nights: loading, or the days (zeros without nights; there is no empty state). */
public sealed interface LastSevenNightsUiState {
    public data object Loading : LastSevenNightsUiState

    public data class Loaded(
        val stats: NightDayStats,
        /** `null` with fewer than 8 recorded days, or equal weeks. */
        val trend: ScoreTrend?
    ) : LastSevenNightsUiState
}
