package com.dardan.sleepguard.adapter.remoteconfig

import com.dardan.sleepguard.core.domain.config.AppConfig
import com.dardan.sleepguard.core.domain.config.AppTab
import com.dardan.sleepguard.core.domain.config.FeatureFlag
import com.dardan.sleepguard.core.domain.config.LearnTab
import com.dardan.sleepguard.core.domain.config.TabSetting
import com.dardan.sleepguard.core.domain.config.UpdateGate
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.intOrNull

/** iOS's keys (`RemoteConfigLoader.Key`, its `docs/remote-config-schema.md`). */
internal object RemoteConfigKeys {
    const val FEATURE_FLAGS = "feature_flags"
    const val TABS = "tabs"
    const val FEATURE_LEARN = "feature_learn"
    const val MINIMUM_VERSION = "minimum_version"
    const val RECOMMENDED_VERSION = "recommended_version"
}

/**
 * iOS's decoding (`RemoteConfigLoader`): [remote] gives a key's value as fetched, or `null` when
 * there is none. A missing value, or one that can't be read as iOS reads it, is [defaults]' value.
 */
internal fun decodeAppConfig(remote: (String) -> String?, defaults: AppConfig): AppConfig = AppConfig(
    flags = remote(RemoteConfigKeys.FEATURE_FLAGS)?.let(::decodeFlags) ?: defaults.flags,
    tabs = remote(RemoteConfigKeys.TABS)?.let(::decodeTabs) ?: defaults.tabs,
    learn = remote(RemoteConfigKeys.FEATURE_LEARN)?.let(::decodeLearn) ?: defaults.learn,
    updateGate = UpdateGate(
        minimumVersion = remote(RemoteConfigKeys.MINIMUM_VERSION) ?: defaults.updateGate.minimumVersion,
        recommendedVersion = remote(RemoteConfigKeys.RECOMMENDED_VERSION) ?: defaults.updateGate.recommendedVersion
    )
)

/** An object of booleans; keys that name no flag are ignored. Any value that isn't a boolean: unreadable (iOS). */
internal fun decodeFlags(json: String): Map<FeatureFlag, Boolean>? {
    val values = (parse(json) as? JsonObject)?.mapValues { (_, value) -> value.boolean() }
    return values?.takeIf { flags -> flags.values.none { it == null } }?.let { flags ->
        FeatureFlag.entries.mapNotNull { flag -> flags[flag.key]?.let { flag to it } }.toMap()
    }
}

/**
 * An array of `{ "tab", "isVisible", "order" }`. An unknown tab, a missing field, or an empty
 * array: unreadable, so every tab shows (iOS's `TabConfig.defaults`).
 */
internal fun decodeTabs(json: String): List<TabSetting>? {
    val tabs = (parse(json) as? JsonArray)?.map { (it as? JsonObject)?.let(::tabSetting) }
    return tabs?.takeIf { it.isNotEmpty() && null !in it }?.filterNotNull()
}

/** One item of `tabs`; `null` when a field is missing or the tab unknown. */
private fun tabSetting(fields: JsonObject): TabSetting? {
    val tab = (fields["tab"] as? JsonPrimitive)?.takeIf { it.isString }?.content?.let(::tabNamed)
    val visible = fields["isVisible"]?.boolean()
    val order = (fields["order"] as? JsonPrimitive)?.intOrNull
    return if (tab != null && visible != null && order != null) TabSetting(tab, visible, order) else null
}

/** `{ "visibility", "url"?, "order"? }`, or a plain boolean (visibility, no page). */
internal fun decodeLearn(json: String): LearnTab? = when (val value = parse(json)) {
    is JsonObject -> value["visibility"]?.boolean()?.let { visible ->
        LearnTab(
            isVisible = visible,
            url = (value["url"] as? JsonPrimitive)?.takeIf { it.isString }?.content,
            order = (value["order"] as? JsonPrimitive)?.intOrNull ?: LearnTab.DEFAULT_ORDER
        )
    }

    is JsonPrimitive -> value.booleanOrNull?.let { LearnTab(isVisible = it, url = null) }

    else -> null
}

/** iOS's names, with the old ones it still accepts for Sessions. */
private fun tabNamed(name: String): AppTab? = when (name) {
    "statistics" -> AppTab.STATISTICS
    "sessions", "results", "media" -> AppTab.SESSIONS
    "settings" -> AppTab.SETTINGS
    "learn" -> AppTab.LEARN
    else -> null
}

private fun JsonElement.boolean(): Boolean? = (this as? JsonPrimitive)?.takeIf { !it.isString }?.booleanOrNull

/** Not JSON: unreadable. */
private fun parse(json: String): JsonElement? = try {
    Json.parseToJsonElement(json)
} catch (_: SerializationException) {
    null
}
