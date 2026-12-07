package com.dardan.sleepguard

import android.content.ActivityNotFoundException
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.core.net.toUri
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.rememberNavBackStack
import com.dardan.sleepguard.core.designsystem.SleepGuardTheme
import com.dardan.sleepguard.core.domain.config.AppConfig
import com.dardan.sleepguard.core.domain.recording.NightRecorder
import com.dardan.sleepguard.feature.briefing.BriefingRoute
import com.dardan.sleepguard.feature.onboarding.OnboardingFinish
import com.dardan.sleepguard.feature.onboarding.OnboardingRoute
import com.dardan.sleepguard.navigation.AppNavDisplay
import com.dardan.sleepguard.navigation.AppNavigator
import com.dardan.sleepguard.navigation.AppRoute
import com.dardan.sleepguard.navigation.AppTabBar
import com.dardan.sleepguard.navigation.RecordingFlow
import com.dardan.sleepguard.navigation.Tab
import com.dardan.sleepguard.platform.NightPermissions
import com.dardan.sleepguard.platform.openLearnPage
import com.dardan.sleepguard.recording.RecordingService
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * The one Activity. Opens on the start tab, or where a deep link points. Until onboarding
 * is finished it shows onboarding instead (iOS's root swap); while a night is under way its
 * screens replace the tabs. Links wait for both. The tabs, and the Learn tab's page, are remote
 * config's (ADR 0017), fetched whenever the app comes to the front.
 */
class MainActivity : ComponentActivity() {
    /** A link that arrived while running, opened once by the composition (UI events are state). */
    private var pendingLink by mutableStateOf<AppRoute?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        // The app is dark in every brand: light status and navigation bar icons, whatever the system theme.
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        super.onCreate(savedInstanceState)
        val graph = (application as SleepGuardApplication).graph
        // On a fresh start the link builds the stacks; after recreation the saved ones win.
        val start = linkIn(intent) ?: AppRoute.Home
        setContent {
            SleepGuardTheme(graph.brand.palette) {
                val initial = remember { start.stacks() }
                val stacks = Tab.entries.associateWith { tab ->
                    key(tab) { rememberNavBackStack(*initial.getValue(tab).toTypedArray()) }
                }
                val selected = rememberSaveable { mutableStateOf(start.tab) }
                val navigator = remember { AppNavigator(stacks, selected, mutableStateOf(Tab.entries)) }
                val config by remember { graph.config }.collectAsStateWithLifecycle(null)
                // The tabs wait for the config, as they wait for the onboarding flag: nothing flashes by.
                var configured by remember { mutableStateOf(false) }
                LaunchedEffect(config) {
                    config?.let { navigator.show(Tab.shown(it)) }
                    configured = config != null
                }
                val night by graph.nightRecorder.state.collectAsStateWithLifecycle()
                val idle = night == NightRecorder.State.Idle
                // Read once: from then on only finishing onboarding ends it, so the stored flag
                // can't take the screen away before it has said how it finished.
                var onboarded by rememberSaveable { mutableStateOf<Boolean?>(null) }
                LaunchedEffect(Unit) {
                    if (onboarded == null) {
                        onboarded = graph.infrastructure.preferences.observe().first().hasCompletedOnboarding
                    }
                }
                LaunchedEffect(pendingLink, idle, onboarded, configured) {
                    if (idle && onboarded == true && configured) {
                        pendingLink?.let(navigator::open)
                        pendingLink = null
                    }
                }
                if (!idle) {
                    RecordingFlow(night, graph)
                } else if (onboarded != true || !configured) {
                    Onboarding(graph, config.takeIf { onboarded == false }) { how ->
                        if (how == OnboardingFinish.START_RECORDING) navigator.open(AppRoute.StartRecording)
                        onboarded = true
                    }
                } else {
                    Tabs(graph, stacks, navigator, learnUrl = config?.learn?.url)
                }
                if (idle) UpdateGate(graph)
            }
        }
    }

    /** The tab bar over the selected tab's stack, and the morning briefing over both. */
    @Composable
    private fun Tabs(graph: AppGraph, stacks: Map<Tab, List<NavKey>>, navigator: AppNavigator, learnUrl: String?) {
        Scaffold(
            containerColor = SleepGuardTheme.palette.bgPrimary,
            bottomBar = { AppTabBar(navigator.tabs, navigator.tab, navigator::select) }
        ) { padding ->
            AppNavDisplay(
                stacks = stacks,
                navigator = navigator,
                graph = graph,
                onStartNight = { startNight(graph, it) },
                onOpenSettings = ::openAppSettings,
                onOpenBatterySettings = ::openBatterySettings,
                onShare = { graph.infrastructure.sharing.share(this, it) },
                learnUrl = learnUrl,
                onOpenLearn = { openLearnPage(it, graph.brand.palette) },
                modifier = Modifier.fillMaxSize().padding(padding).consumeWindowInsets(padding)
            )
        }
        // Once per launch, over the tabs: never over onboarding or a night under way.
        BriefingRoute(viewModel(key = "briefing") { graph.briefingViewModel() })
    }

    /** Launch and every return to the front: new remote config (Firebase throttles the fetches). */
    override fun onStart() {
        super.onStart()
        val graph = (application as SleepGuardApplication).graph
        graph.applicationScope.launch { graph.infrastructure.config.refresh() }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        linkIn(intent)?.let { pendingLink = it }
    }

    /** Start, while the app is visible: the night, and the service that keeps it alive. */
    private fun startNight(graph: AppGraph, delayMinutes: Int) {
        if (graph.nightRecorder.state.value != NightRecorder.State.Idle) return
        graph.nightRecorder.begin(delayMinutes)
        RecordingService.start(this)
    }

    private fun openAppSettings() {
        startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, "package:$packageName".toUri()))
    }

    /**
     * Onboarding, its pages as [config] has them; without one (the flag or the config still being
     * read, or onboarding done) the bare background, so nothing flashes by.
     */
    @Composable
    private fun Onboarding(graph: AppGraph, config: AppConfig?, onFinished: (OnboardingFinish) -> Unit) {
        Box(Modifier.fillMaxSize().background(SleepGuardTheme.palette.bgPrimary).safeDrawingPadding()) {
            if (config != null) {
                OnboardingRoute(
                    viewModel { graph.onboardingViewModel(config) },
                    appName = stringResource(R.string.app_name),
                    permissions = NightPermissions.onboarding,
                    healthAccess = graph.brand.health?.requestAccess,
                    onOpenBatterySettings = ::openBatterySettings,
                    onFinished = onFinished
                )
            }
        }
    }

    /** The system's list of apps it may stop in the background; the app's own settings where a maker dropped it. */
    private fun openBatterySettings() {
        try {
            startActivity(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS))
        } catch (_: ActivityNotFoundException) {
            openAppSettings()
        }
    }

    private fun linkIn(intent: Intent): AppRoute? =
        intent.dataString?.let { AppRoute.parse(it, BuildConfig.DEEP_LINK_SCHEME) }
}
