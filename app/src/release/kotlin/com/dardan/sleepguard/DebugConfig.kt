package com.dardan.sleepguard

import androidx.compose.runtime.Composable

/** Release builds have no Debug Config: no overrides, so Settings has no row for it, and no screen. */
object DebugConfig {
    @Suppress("UNUSED_PARAMETER")
    @Composable
    fun Screen(graph: AppGraph) = Unit
}
