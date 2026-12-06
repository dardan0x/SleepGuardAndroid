package com.dardan.sleepguard.feature.nightdetail

import com.dardan.sleepguard.core.domain.model.NightEventId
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
        val stages: SleepStagesCard? = null,
        /** The clip each row shares, by the row's id; a row without one (none kept, or swept) has no Share. */
        val clips: Map<NightEventId, String> = emptyMap(),
        /** The PDF report is being made: its button waits. */
        val isMakingReport: Boolean = false,
        /** A file to hand to the share sheet; the route shares it, then calls `onShared`. */
        val share: ShareRequest? = null,
        val alert: NightDetailAlert? = null
    ) : NightDetailUiState
}

/** A file the night detail asks the app to share, by name in its folder. */
public sealed interface ShareRequest {
    public val fileName: String

    /** The night's PDF, in the report writer's folder. */
    public data class Report(override val fileName: String) : ShareRequest

    /** An event's clip, in the clips folder. */
    public data class Clip(override val fileName: String) : ShareRequest
}

public enum class NightDetailAlert {
    /** The PDF couldn't be made; the button tries again. */
    REPORT_FAILED
}
