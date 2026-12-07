package com.dardan.sleepguard

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import com.dardan.sleepguard.core.domain.port.ConfigOverrideStore
import com.dardan.sleepguard.feature.debugconfig.DebugConfigRoute
import com.dardan.sleepguard.feature.debugconfig.DebugConfigViewModel

/**
 * Debug builds only: Debug Config (iOS's `DebugConfigView`), over [Infrastructure.configOverrides].
 * The release build's version shows nothing, and the release build doesn't link `:feature:debugconfig`.
 */
object DebugConfig {
    /** Wiring, as [AppGraph]'s factories: the config in effect and the overrides it shows. */
    fun newViewModel(graph: AppGraph, overrides: ConfigOverrideStore): DebugConfigViewModel =
        DebugConfigViewModel(graph.config, overrides)

    @Composable
    fun Screen(graph: AppGraph) {
        val overrides = graph.infrastructure.configOverrides ?: return
        DebugConfigRoute(viewModel { newViewModel(graph, overrides) }, BuildConfig.VERSION_NAME)
    }
}
