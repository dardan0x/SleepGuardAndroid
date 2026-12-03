package com.dardan.sleepguard.navigation

import androidx.navigation3.runtime.NavKey
import com.dardan.sleepguard.core.domain.model.NightId

/**
 * Every navigation decision, over the back stack's list. A plain class: tests
 * drive it on a `mutableListOf()`.
 */
class AppNavigator(private val backStack: MutableList<NavKey>) {
    fun openNight(id: NightId) {
        backStack += NightDetailKey(id.value)
    }

    /** Pops the top destination; the first one stays (the system then leaves the app). */
    fun back() {
        if (backStack.size > 1) backStack.removeAt(backStack.lastIndex)
    }

    /** Replaces the back stack with the one [route] builds (a deep link). */
    fun open(route: AppRoute) {
        val keys = route.backStack()
        backStack.clear()
        backStack.addAll(keys)
    }
}
