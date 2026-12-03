package com.dardan.sleepguard.feature.statistics

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dardan.sleepguard.core.domain.model.NightSummary
import com.dardan.sleepguard.core.domain.port.NightRepository
import com.dardan.sleepguard.core.domain.rules.NightDashboard
import com.dardan.sleepguard.core.domain.rules.NightDay
import java.time.Clock
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

/** The dashboard, live: rebuilt from every list of nights, on [clock]'s time and zone. */
public class StatisticsViewModel(
    // A plain read: the port itself (domain-layer.md).
    nights: NightRepository,
    private val clock: Clock
) : ViewModel() {
    public val uiState: StateFlow<StatisticsUiState> = nights.observeSummaries()
        .map(::stateOf)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(KEEP_ALIVE_MS), StatisticsUiState.Loading)

    private fun stateOf(nights: List<NightSummary>): StatisticsUiState {
        val now = clock.instant()
        val dashboard = NightDashboard.make(nights, now, clock.zone) ?: return StatisticsUiState.Empty
        return StatisticsUiState.Loaded(
            dashboard = dashboard,
            week = dashboard.week(now, clock.zone),
            chartDays = NightDay.days(dashboard.recent, clock.zone),
            zone = clock.zone
        )
    }
}

/** Keeps the nights observed across a configuration change (presentation-layer.md). */
internal const val KEEP_ALIVE_MS = 5_000L
