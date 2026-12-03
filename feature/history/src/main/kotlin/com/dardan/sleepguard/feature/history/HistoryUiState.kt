package com.dardan.sleepguard.feature.history

import com.dardan.sleepguard.core.domain.model.NightSummary

/** What History shows: one content case, and the alert that is due, if any. */
public data class HistoryUiState(val content: Content, val alert: HistoryAlert? = null) {
    public sealed interface Content {
        public data object Loading : Content

        public data object Empty : Content

        /** Newest first. */
        public data class Loaded(val nights: List<NightSummary>) : Content
    }
}

/** An alert the screen shows until it is answered or dismissed. */
public sealed interface HistoryAlert {
    public data class ConfirmDelete(val night: NightSummary) : HistoryAlert

    public data object DeleteFailed : HistoryAlert
}
