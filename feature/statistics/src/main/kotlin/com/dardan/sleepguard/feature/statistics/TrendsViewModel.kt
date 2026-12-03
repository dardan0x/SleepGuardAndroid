package com.dardan.sleepguard.feature.statistics

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dardan.sleepguard.core.domain.port.NightRepository
import com.dardan.sleepguard.core.domain.rules.NightDay
import com.dardan.sleepguard.core.domain.rules.NightPeriod
import java.time.Clock
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

/** The period Trends shows. */
public enum class TrendsRange(public val days: Int) {
    WEEK(WEEK_DAYS),
    MONTH(MONTH_DAYS)
}

private const val WEEK_DAYS = 7
private const val MONTH_DAYS = 30

/** Trends, live: the last week's or month's nights, and the range picked. */
public class TrendsViewModel(nights: NightRepository, private val clock: Clock) : ViewModel() {
    private val range = MutableStateFlow(TrendsRange.WEEK)

    public val uiState: StateFlow<TrendsUiState> =
        combine(nights.observeSummaries(), range) { list, range ->
            val period = NightPeriod.lastDays(range.days, list, clock.instant(), clock.zone)
            TrendsUiState.Loaded(range, period, NightDay.days(period.nights, clock.zone))
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(KEEP_ALIVE_MS), TrendsUiState.Loading)

    public fun onRangeSelected(range: TrendsRange) {
        this.range.value = range
    }
}

/** Trends: loading, or the period with its numbers (0 without nights; there is no empty state). */
public sealed interface TrendsUiState {
    public data object Loading : TrendsUiState

    public data class Loaded(
        val range: TrendsRange,
        val period: NightPeriod,
        /** One bar per day with nights, oldest first. */
        val bars: List<NightDay>
    ) : TrendsUiState
}
