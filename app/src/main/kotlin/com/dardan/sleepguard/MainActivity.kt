package com.dardan.sleepguard

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.navigation3.runtime.rememberNavBackStack
import com.dardan.sleepguard.core.designsystem.SleepGuardTheme
import com.dardan.sleepguard.navigation.AppNavDisplay
import com.dardan.sleepguard.navigation.AppNavigator
import com.dardan.sleepguard.navigation.AppRoute
import com.dardan.sleepguard.navigation.AppTabBar
import com.dardan.sleepguard.navigation.Tab

/** The one Activity. Opens on the start tab, or where a deep link points. */
class MainActivity : ComponentActivity() {
    /** A link that arrived while running, opened once by the composition (UI events are state). */
    private var pendingLink by mutableStateOf<AppRoute?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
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
                val navigator = remember { AppNavigator(stacks, selected) }
                LaunchedEffect(pendingLink) {
                    pendingLink?.let(navigator::open)
                    pendingLink = null
                }
                Scaffold(
                    containerColor = SleepGuardTheme.palette.bgPrimary,
                    bottomBar = { AppTabBar(navigator.tab, navigator::select) }
                ) { padding ->
                    AppNavDisplay(
                        stacks = stacks,
                        navigator = navigator,
                        graph = graph,
                        modifier = Modifier.fillMaxSize().padding(padding).consumeWindowInsets(padding)
                    )
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        linkIn(intent)?.let { pendingLink = it }
    }

    private fun linkIn(intent: Intent): AppRoute? =
        intent.dataString?.let { AppRoute.parse(it, BuildConfig.DEEP_LINK_SCHEME) }
}
