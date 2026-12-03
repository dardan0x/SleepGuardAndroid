package com.dardan.sleepguard.navigation

import androidx.compose.runtime.MutableState
import androidx.navigation3.runtime.NavKey
import com.dardan.sleepguard.core.domain.model.NightId

/**
 * Every navigation decision, over one back stack per tab and the selected tab.
 * A plain class: tests drive it on `mutableListOf()`s and a `mutableStateOf`.
 */
class AppNavigator(private val stacks: Map<Tab, MutableList<NavKey>>, private val selected: MutableState<Tab>) {
    val tab: Tab get() = selected.value

    /** The selected tab's stack: what the screen shows. */
    val current: List<NavKey> get() = stack(tab)

    /** Back at the root of a tab other than the start one goes to the start tab (the system won't). */
    val handlesRootBack: Boolean get() = current.size == 1 && tab != Tab.START

    /** Another tab: shows it as it was left. The selected tab again: back to its root. */
    fun select(tab: Tab) {
        if (tab == this.tab) {
            stack(tab).apply { subList(1, size).clear() }
        } else {
            selected.value = tab
        }
    }

    /** Opens [key] on the selected tab. */
    fun push(key: NavKey) {
        stack(tab) += key
    }

    fun openNight(id: NightId) = push(NightDetailKey(id.value))

    /** Pops the top destination; at a tab's root, goes to the start tab; at the start tab's root, nothing. */
    fun back() {
        val stack = stack(tab)
        when {
            stack.size > 1 -> stack.removeAt(stack.lastIndex)
            tab != Tab.START -> selected.value = Tab.START
        }
    }

    /** A link: replaces its tab's stack with the route's and selects that tab; other tabs stay. */
    fun open(route: AppRoute) {
        stack(route.tab).apply {
            clear()
            addAll(route.backStack())
        }
        selected.value = route.tab
    }

    private fun stack(tab: Tab): MutableList<NavKey> = stacks.getValue(tab)
}
