package com.dardan.sleepguard.feature.statistics

import com.dardan.sleepguard.core.domain.rules.NightDashboard
import com.dardan.sleepguard.core.domain.rules.NightDay
import java.time.ZoneId

/** The dashboard: loading, no nights yet, or the nights' dashboard (with the profile prompt, when due). */
public sealed interface StatisticsUiState {
    public data object Loading : StatisticsUiState

    public data object Empty : StatisticsUiState

    public data class Loaded(
        val dashboard: NightDashboard,
        /** The week strip: 7 days ending today. */
        val week: List<NightDashboard.WeekDay>,
        /** The 7-night chart: the recent nights by day, oldest first. */
        val chartDays: List<NightDay>,
        /** For the latest night's times. */
        val zone: ZoneId,
        /** The card asking for the profile, above the dashboard. */
        val showsProfilePrompt: Boolean = false
    ) : StatisticsUiState
}
