package com.dardan.sleepguard

import androidx.activity.compose.LocalActivity
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import com.dardan.sleepguard.feature.update.UpdateGateRoute
import com.dardan.sleepguard.platform.openStorePage

/**
 * Remote config's update gate over onboarding or the tabs (iOS overlays the whole app); never over
 * a night under way, which the caller leaves out. A required update leaves the app on Back.
 */
@Composable
fun UpdateGate(graph: AppGraph) {
    val activity = LocalActivity.current ?: return
    UpdateGateRoute(
        viewModel(key = "update") { graph.updateGateViewModel() },
        appName = stringResource(R.string.app_name),
        onUpdate = activity::openStorePage,
        onLeave = activity::finish
    )
}
