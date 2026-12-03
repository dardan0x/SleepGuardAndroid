package com.dardan.sleepguard.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.dardan.sleepguard.AppGraph
import com.dardan.sleepguard.core.domain.model.NightId
import com.dardan.sleepguard.feature.history.HistoryRoute
import com.dardan.sleepguard.feature.nightdetail.NightDetailRoute

/**
 * Shows the top of the back stack. Each entry gets its own saved state and
 * ViewModel store, builds its ViewModel from [graph], and maps the feature's
 * intents to [navigator].
 */
@Composable
fun AppNavDisplay(backStack: List<NavKey>, navigator: AppNavigator, graph: AppGraph, modifier: Modifier = Modifier) {
    NavDisplay(
        backStack = backStack,
        modifier = modifier,
        onBack = navigator::back,
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator()
        ),
        entryProvider = entryProvider {
            entry<HistoryKey> {
                HistoryRoute(viewModel { graph.historyViewModel() }, onOpenNight = navigator::openNight)
            }
            entry<NightDetailKey> { key ->
                NightDetailRoute(
                    viewModel { graph.nightDetailViewModel(NightId(key.nightId)) },
                    onBack = navigator::back
                )
            }
        }
    )
}
