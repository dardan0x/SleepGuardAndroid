package com.dardan.sleepguard.navigation

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberDecoratedNavEntries
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.dardan.sleepguard.AppGraph
import com.dardan.sleepguard.BuildConfig
import com.dardan.sleepguard.DebugConfig
import com.dardan.sleepguard.R
import com.dardan.sleepguard.core.domain.model.NightEventId
import com.dardan.sleepguard.core.domain.model.NightId
import com.dardan.sleepguard.feature.history.HistoryRoute
import com.dardan.sleepguard.feature.learn.LearnScreen
import com.dardan.sleepguard.feature.nightdetail.NightDetailRoute
import com.dardan.sleepguard.feature.nightdetail.PlayerRoute
import com.dardan.sleepguard.feature.nightdetail.ShareRequest
import com.dardan.sleepguard.feature.profile.ProfileEditorRoute
import com.dardan.sleepguard.feature.recording.PrestartRoute
import com.dardan.sleepguard.feature.settings.SettingsRoute
import com.dardan.sleepguard.feature.statistics.CalendarRoute
import com.dardan.sleepguard.feature.statistics.LastSevenNightsRoute
import com.dardan.sleepguard.feature.statistics.StatisticsRoute
import com.dardan.sleepguard.feature.statistics.TrendsRoute
import com.dardan.sleepguard.platform.NightPermissions

/**
 * Shows the selected tab's stack. Every tab's entries stay decorated while
 * another tab shows, so each keeps its saved state and ViewModels. Each entry
 * builds its ViewModel from [graph] and maps the feature's intents to [navigator].
 */
@Composable
fun AppNavDisplay(
    stacks: Map<Tab, List<NavKey>>,
    navigator: AppNavigator,
    graph: AppGraph,
    onStartNight: (delayMinutes: Int) -> Unit,
    onOpenSettings: () -> Unit,
    onOpenBatterySettings: () -> Unit,
    onShare: (ShareRequest) -> Unit,
    /** The Learn tab's page (remote config); `null`: "No content available." */
    learnUrl: String?,
    onOpenLearn: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val provider = entryProvider<NavKey> {
        entry<StatisticsKey> {
            StatisticsRoute(
                viewModel { graph.statisticsViewModel() },
                onShowTrends = { navigator.push(TrendsKey) },
                onShowCalendar = { navigator.push(CalendarKey) },
                onShowLastSevenNights = { navigator.push(LastSevenNightsKey) },
                onStartRecording = { navigator.push(PrestartKey) },
                onOpenProfile = { navigator.push(ProfileKey) }
            )
        }
        entry<PrestartKey> {
            PrestartRoute(
                viewModel { graph.prestartViewModel() },
                recordMelody = graph.infrastructure.sounds?.let { viewModel { graph.recordMelodyViewModel(it) } },
                appName = stringResource(R.string.app_name),
                permissions = NightPermissions.night,
                onStartNight = {
                    navigator.back()
                    onStartNight(it)
                },
                onCancel = navigator::back,
                onOpenSettings = onOpenSettings,
                onOpenBatterySettings = onOpenBatterySettings
            )
        }
        entry<TrendsKey> { TrendsRoute(viewModel { graph.trendsViewModel() }, onBack = navigator::back) }
        entry<CalendarKey> {
            CalendarRoute(
                viewModel {
                    graph.calendarViewModel()
                },
                onOpenNight = navigator::openNight,
                onBack = navigator::back
            )
        }
        entry<LastSevenNightsKey> {
            LastSevenNightsRoute(
                viewModel { graph.lastSevenNightsViewModel() },
                onOpenNight = navigator::openNight,
                onBack = navigator::back
            )
        }
        entry<HistoryKey> {
            HistoryRoute(viewModel { graph.historyViewModel() }, onOpenNight = navigator::openNight)
        }
        entry<LearnKey> { LearnScreen(learnUrl, onOpen = onOpenLearn) }
        entry<SettingsKey> {
            SettingsRoute(
                viewModel { graph.settingsViewModel() },
                version = BuildConfig.VERSION_NAME,
                healthAccess = graph.brand.health?.requestAccess,
                onOpenSystemSettings = onOpenSettings,
                onOpenBatterySettings = onOpenBatterySettings,
                onOpenProfile = { navigator.push(ProfileKey) },
                onOpenDebugConfig = graph.infrastructure.configOverrides?.let { { navigator.push(DebugConfigKey) } }
            )
        }
        entry<DebugConfigKey>(metadata = BottomSheetSceneStrategy.bottomSheet()) { DebugConfig.Screen(graph) }
        entry<ProfileKey>(metadata = BottomSheetSceneStrategy.bottomSheet()) {
            ProfileEditorRoute(viewModel { graph.profileEditorViewModel() }, onClose = navigator::back)
        }
        entry<NightDetailKey> { key ->
            NightDetailRoute(
                viewModel { graph.nightDetailViewModel(NightId(key.nightId)) },
                onBack = navigator::back,
                onPlayEvent = { navigator.push(PlayerKey(key.nightId, it.value)) },
                onShare = onShare
            )
        }
        entry<PlayerKey>(metadata = BottomSheetSceneStrategy.bottomSheet()) { key ->
            PlayerRoute(
                viewModel { graph.playerViewModel(NightId(key.nightId), NightEventId(key.eventId)) },
                onClose = navigator::back
            )
        }
    }
    val entries = Tab.entries.associateWith { tab -> key(tab) { rememberTabEntries(stacks.getValue(tab), provider) } }
    // NavDisplay handles Back above a root; at another tab's root, Back goes to the start tab.
    BackHandler(enabled = navigator.handlesRootBack, onBack = navigator::back)
    NavDisplay(
        entries = entries.getValue(navigator.tab),
        modifier = modifier,
        sceneStrategies = listOf(remember { BottomSheetSceneStrategy() }),
        onBack = navigator::back
    )
}

@Composable
private fun rememberTabEntries(stack: List<NavKey>, provider: (NavKey) -> NavEntry<NavKey>): List<NavEntry<NavKey>> =
    rememberDecoratedNavEntries(
        stack,
        listOf(rememberSaveableStateHolderNavEntryDecorator(), rememberViewModelStoreNavEntryDecorator()),
        provider
    )
