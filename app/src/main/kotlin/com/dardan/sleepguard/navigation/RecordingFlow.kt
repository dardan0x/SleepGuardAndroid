package com.dardan.sleepguard.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import com.dardan.sleepguard.AppGraph
import com.dardan.sleepguard.core.domain.recording.NightRecorder
import com.dardan.sleepguard.feature.recording.BedsideClockRoute
import com.dardan.sleepguard.feature.recording.CountdownRoute
import com.dardan.sleepguard.feature.recording.SessionSummaryRoute

/**
 * The night's screens, chosen by the night itself rather than a back stack: the
 * countdown while it waits, the bedside clock while it records, the summary once it
 * stopped. Each night gets its own ViewModels (keyed by the night).
 */
@Composable
fun RecordingFlow(state: NightRecorder.State, graph: AppGraph) {
    when (state) {
        NightRecorder.State.Idle -> Unit

        is NightRecorder.State.Waiting ->
            CountdownRoute(viewModel(key = "countdown-${state.target}") { graph.countdownViewModel() })

        is NightRecorder.State.Recording ->
            BedsideClockRoute(viewModel(key = "bedside-${state.start}") { graph.bedsideClockViewModel() })

        is NightRecorder.State.Finished -> SessionSummaryRoute(
            viewModel(key = "summary-${state.night.id.value}") { graph.sessionSummaryViewModel(state.night) }
        )
    }
}
