package com.dardan.sleepguard.feature.statistics

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dardan.sleepguard.core.domain.model.NightId

/*
 * The four screens, each connected to its ViewModel. Lambdas go out to the app,
 * which navigates; the screens never do.
 */

/** The dashboard. [onOpenProfile] opens the profile editor from the prompt card. */
@Composable
public fun StatisticsRoute(
    viewModel: StatisticsViewModel,
    onShowTrends: () -> Unit,
    onShowCalendar: () -> Unit,
    onShowLastSevenNights: () -> Unit,
    onStartRecording: () -> Unit,
    onOpenProfile: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    StatisticsScreen(
        state,
        StatisticsActions(
            onShowTrends,
            onShowCalendar,
            onShowLastSevenNights,
            onStartRecording,
            onOpenProfile,
            viewModel::onProfilePromptDismissed
        )
    )
}

@Composable
public fun TrendsRoute(viewModel: TrendsViewModel, onBack: () -> Unit) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    TrendsScreen(state, viewModel::onRangeSelected, onBack)
}

@Composable
public fun CalendarRoute(viewModel: CalendarViewModel, onOpenNight: (NightId) -> Unit, onBack: () -> Unit) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    CalendarScreen(
        state,
        CalendarActions(
            onPreviousMonth = viewModel::onPreviousMonth,
            onNextMonth = viewModel::onNextMonth,
            onToday = viewModel::onToday,
            onDaySelected = viewModel::onDaySelected,
            onOpenNight = onOpenNight,
            onBack = onBack
        )
    )
}

@Composable
public fun LastSevenNightsRoute(
    viewModel: LastSevenNightsViewModel,
    onOpenNight: (NightId) -> Unit,
    onBack: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LastSevenNightsScreen(state, onOpenNight, onBack)
}
