package com.dardan.sleepguard

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.navigation3.runtime.rememberNavBackStack
import com.dardan.sleepguard.core.designsystem.SleepGuardTheme
import com.dardan.sleepguard.navigation.AppNavDisplay
import com.dardan.sleepguard.navigation.AppNavigator
import com.dardan.sleepguard.navigation.AppRoute

/** The one Activity. Opens at History, or where a deep link points. */
class MainActivity : ComponentActivity() {
    /** A link that arrived while running, opened once by the composition (UI events are state). */
    private var pendingLink by mutableStateOf<AppRoute?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        val graph = (application as SleepGuardApplication).graph
        // On a fresh start the link builds the stack; after recreation the saved stack wins.
        val start = linkIn(intent) ?: AppRoute.History
        setContent {
            SleepGuardTheme(graph.brand.palette) {
                val backStack = rememberNavBackStack(*start.backStack().toTypedArray())
                val navigator = remember(backStack) { AppNavigator(backStack) }
                LaunchedEffect(pendingLink) {
                    pendingLink?.let(navigator::open)
                    pendingLink = null
                }
                AppNavDisplay(
                    backStack = backStack,
                    navigator = navigator,
                    graph = graph,
                    modifier = Modifier
                        .fillMaxSize()
                        .background(SleepGuardTheme.palette.bgPrimary)
                        .safeDrawingPadding()
                )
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
