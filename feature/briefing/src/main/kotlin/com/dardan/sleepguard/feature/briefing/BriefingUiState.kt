package com.dardan.sleepguard.feature.briefing

import com.dardan.sleepguard.core.domain.briefing.Briefing

/** The morning briefing sheet: nothing to show, or the briefing about the latest night. */
public sealed interface BriefingUiState {
    /** Not due, turned off, still being prepared, or closed. */
    public data object Hidden : BriefingUiState

    /** [answerFailed]: a survey answer couldn't be stored; the sheet says so before it closes. */
    public data class Showing(val briefing: Briefing, val answerFailed: Boolean = false) : BriefingUiState
}
