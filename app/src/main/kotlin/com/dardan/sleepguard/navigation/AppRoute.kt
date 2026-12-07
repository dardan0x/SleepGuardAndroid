package com.dardan.sleepguard.navigation

import androidx.navigation3.runtime.NavKey
import com.dardan.sleepguard.core.domain.model.NightId
import java.net.URI
import java.net.URISyntaxException

/** Where a link leads: a tab, and that tab's back stack beneath the destination. */
sealed interface AppRoute {
    val tab: Tab

    fun backStack(): List<NavKey>

    /** Every tab's starting stack: this route's for its tab, the others at their roots. */
    fun stacks(): Map<Tab, List<NavKey>> = Tab.entries.associateWith { if (it == tab) backStack() else listOf(it.root) }

    /** Statistics at its root; the first tab shown instead when remote config hides Statistics. */
    data object Home : AppRoute {
        override val tab = Tab.STATISTICS

        override fun backStack(): List<NavKey> = listOf(tab.root)
    }

    /** A night, with History beneath it. */
    data class Night(val id: NightId) : AppRoute {
        override val tab = Tab.HISTORY

        override fun backStack(): List<NavKey> = listOf(HistoryKey, NightDetailKey(id.value))
    }

    /** Last 7 Nights, with the dashboard beneath it. */
    data object LastSevenNights : AppRoute {
        override val tab = Tab.STATISTICS

        override fun backStack(): List<NavKey> = listOf(StatisticsKey, LastSevenNightsKey)
    }

    /** The prestart, over the dashboard. A link never starts a night by itself (security-and-privacy.md). */
    data object StartRecording : AppRoute {
        override val tab = Tab.STATISTICS

        override fun backStack(): List<NavKey> = listOf(StatisticsKey, PrestartKey)
    }

    companion object {
        private const val NIGHT = "night"
        private const val START = "start"
        private const val LAST_SEVEN_NIGHTS = "last7nights"
        private val ID = Regex("[A-Za-z0-9-]{1,64}")

        /**
         * `<scheme>://night/<id>` → [Night]; `<scheme>://last7nights` → [LastSevenNights];
         * `<scheme>://start` → [StartRecording].
         * Anything else (another scheme, an unknown path, a malformed id) opens [Home].
         */
        fun parse(link: String, scheme: String): AppRoute {
            val segments = segments(link, scheme).orEmpty()
            val id = segments.takeIf { it.size == 2 && it[0] == NIGHT }?.get(1)
            return when {
                id != null && ID.matches(id) -> Night(NightId(id))
                segments == listOf(LAST_SEVEN_NIGHTS) -> LastSevenNights
                segments == listOf(START) -> StartRecording
                else -> Home
            }
        }

        /** The link's host and path segments; `null` when it isn't a link in [scheme]. */
        private fun segments(link: String, scheme: String): List<String>? {
            val uri = try {
                URI(link)
            } catch (_: URISyntaxException) {
                null
            }
            return uri?.takeIf { scheme.equals(it.scheme, ignoreCase = true) }?.let {
                listOfNotNull(it.host) + it.path.orEmpty().split('/').filter(String::isNotEmpty)
            }
        }
    }
}
