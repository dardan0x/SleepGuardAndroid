package com.dardan.sleepguard.navigation

import androidx.navigation3.runtime.NavKey
import com.dardan.sleepguard.core.domain.model.NightId
import java.net.URI
import java.net.URISyntaxException

/** Where a link leads, and the back stack beneath it: a night opens with History under it. */
sealed interface AppRoute {
    fun backStack(): List<NavKey>

    data object History : AppRoute {
        override fun backStack(): List<NavKey> = listOf(HistoryKey)
    }

    data class Night(val id: NightId) : AppRoute {
        override fun backStack(): List<NavKey> = listOf(HistoryKey, NightDetailKey(id.value))
    }

    companion object {
        private const val NIGHT = "night"
        private val ID = Regex("[A-Za-z0-9-]{1,64}")

        /**
         * `<scheme>://night/<id>` → [Night]. Anything else (another scheme, an
         * unknown path, a malformed id) opens the start, [History].
         */
        fun parse(link: String, scheme: String): AppRoute {
            val id = segments(link, scheme)?.takeIf { it.size == 2 && it[0] == NIGHT }?.get(1)
            return if (id != null && ID.matches(id)) Night(NightId(id)) else History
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
