package com.dardan.sleepguard.adapter.remoteconfig

import com.dardan.sleepguard.core.domain.config.AppConfig
import com.dardan.sleepguard.core.domain.config.AppTab
import com.dardan.sleepguard.core.domain.config.FeatureFlag
import com.dardan.sleepguard.core.domain.config.LearnTab
import com.dardan.sleepguard.core.domain.config.TabSetting
import com.dardan.sleepguard.core.domain.config.UpdateGate
import kotlin.test.assertEquals
import kotlin.test.assertNull
import org.junit.Test

/** iOS's schema (`docs/remote-config-schema.md`) and its loader's fallbacks. */
class RemoteConfigDecodingTest {
    private val brandLearn = LearnTab(isVisible = true, url = null)
    private val defaults = AppConfig.defaults(brandLearn)

    private fun decode(vararg values: Pair<String, String>) = decodeAppConfig(values.toMap()::get, defaults)

    @Test
    fun `nothing fetched is the built-in config`() {
        assertEquals(defaults, decode())
    }

    @Test
    fun `the schema's flags read by their keys, iOS's interrupter key included`() {
        val flags = decodeFlags("""{"sleepBriefing": false, "soothingMelody": false, "notifications": true}""")
        assertEquals(
            mapOf(
                FeatureFlag.SLEEP_BRIEFING to false,
                FeatureFlag.SNORE_INTERRUPTER to false,
                FeatureFlag.NOTIFICATIONS to true
            ),
            flags
        )
    }

    @Test
    fun `an unknown flag is ignored, and a missing one keeps its default`() {
        val config = decode(RemoteConfigKeys.FEATURE_FLAGS to """{"teleport": false, "trends": false}""")
        assertEquals(mapOf(FeatureFlag.TRENDS to false), config.flags)
        assertEquals(true, config.isEnabled(FeatureFlag.CALENDAR))
    }

    @Test
    fun `a flag that isn't a boolean makes the whole object unreadable, as on iOS`() {
        assertNull(decodeFlags("""{"trends": false, "calendar": "no"}"""))
        assertEquals(defaults.flags, decode(RemoteConfigKeys.FEATURE_FLAGS to """{"calendar": 0}""").flags)
    }

    @Test
    fun `the schema's tabs read with their visibility and order`() {
        val json = """
            [
              { "tab": "statistics", "isVisible": true, "order": 0 },
              { "tab": "sessions",   "isVisible": false, "order": 1 },
              { "tab": "settings",   "isVisible": true, "order": 2 }
            ]
        """
        assertEquals(
            listOf(
                TabSetting(AppTab.STATISTICS, isVisible = true, order = 0),
                TabSetting(AppTab.SESSIONS, isVisible = false, order = 1),
                TabSetting(AppTab.SETTINGS, isVisible = true, order = 2)
            ),
            decodeTabs(json)
        )
    }

    @Test
    fun `Sessions' old names still read as Sessions`() {
        listOf("results", "media").forEach {
            assertEquals(
                AppTab.SESSIONS,
                decodeTabs("""[{"tab": "$it", "isVisible": true, "order": 0}]""")?.single()?.tab
            )
        }
    }

    @Test
    fun `an unknown tab, a missing field or an empty list shows every tab`() {
        listOf(
            """[{"tab": "media", "isVisible": true, "order": 0}, {"tab": "watch", "isVisible": true, "order": 1}]""",
            """[{"tab": "settings", "order": 1}]""",
            "[]"
        ).forEach { assertEquals(TabSetting.defaults, decode(RemoteConfigKeys.TABS to it).tabs, it) }
    }

    @Test
    fun `Learn reads as an object, its order defaulting to after Sessions`() {
        assertEquals(
            LearnTab(isVisible = true, url = "https://example.com/learn", order = 1),
            decodeLearn("""{"visibility": true, "url": "https://example.com/learn", "order": 1}""")
        )
        assertEquals(LearnTab(isVisible = true, url = null, order = 2), decodeLearn("""{"visibility": true}"""))
    }

    @Test
    fun `Learn reads as a plain boolean, with no page`() {
        assertEquals(LearnTab(isVisible = false, url = null), decodeLearn("false"))
        assertEquals(LearnTab(isVisible = true, url = null), decodeLearn("true"))
    }

    @Test
    fun `an unreadable Learn value keeps the brand's`() {
        listOf("""{"url": "https://example.com"}""", "\"yes\"", "{not json").forEach {
            assertEquals(brandLearn, decode(RemoteConfigKeys.FEATURE_LEARN to it).learn, it)
        }
    }

    @Test
    fun `the update thresholds read as given, each defaulting to no gate`() {
        assertEquals(
            UpdateGate(minimumVersion = "1.2.0", recommendedVersion = "0.0.0"),
            decode(RemoteConfigKeys.MINIMUM_VERSION to "1.2.0").updateGate
        )
    }

    @Test
    fun `text that isn't JSON is unreadable everywhere`() {
        val config = decode(
            RemoteConfigKeys.FEATURE_FLAGS to "{",
            RemoteConfigKeys.TABS to "tabs",
            RemoteConfigKeys.FEATURE_LEARN to ""
        )
        assertEquals(defaults, config)
    }
}
