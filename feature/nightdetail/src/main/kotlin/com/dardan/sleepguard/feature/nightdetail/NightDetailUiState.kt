package com.dardan.sleepguard.feature.nightdetail

import com.dardan.sleepguard.core.domain.model.NightSummary
import com.dardan.sleepguard.core.domain.rules.EventFilter
import com.dardan.sleepguard.core.domain.rules.EventListRow
import kotlin.time.Duration

/** What the night detail shows. */
public sealed interface NightDetailUiState {
    public data object Loading : NightDetailUiState

    /** The night isn't stored (deleted, or a link to a night that never existed). */
    public data object NotFound : NightDetailUiState

    /** Loading failed; `retry` tries again. */
    public data object Error : NightDetailUiState

    public data class Loaded(
        val summary: NightSummary,
        /** End − start, gaps included. */
        val duration: Duration,
        /** Events that aren't snoring. */
        val disturbances: Int,
        /** The filters to offer; empty when there is one kind of event (no picker). */
        val filters: List<EventFilter>,
        val filter: EventFilter,
        /** The event list under [filter], in time order. */
        val rows: List<EventListRow>,
        /** The sleep-stages card; `null` for a night without stages. */
        val stages: SleepStagesCard? = null
    ) : NightDetailUiState
}
