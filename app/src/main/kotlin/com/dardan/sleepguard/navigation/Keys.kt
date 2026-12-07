package com.dardan.sleepguard.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

/*
 * The app's destinations. Saved with the back stacks, so they carry ids and plain
 * values only; a destination loads its own data (navigation.md).
 */

@Serializable
data object StatisticsKey : NavKey

@Serializable
data object TrendsKey : NavKey

@Serializable
data object CalendarKey : NavKey

@Serializable
data object LastSevenNightsKey : NavKey

@Serializable
data object HistoryKey : NavKey

@Serializable
data object LearnKey : NavKey

@Serializable
data object SettingsKey : NavKey

@Serializable
data class NightDetailKey(val nightId: String) : NavKey

@Serializable
data object PrestartKey : NavKey

/** The profile editor sheet, over Statistics or Settings. */
@Serializable
data object ProfileKey : NavKey

/** Debug Config, over Settings; debug builds only (release shows nothing for it, and never opens it). */
@Serializable
data object DebugConfigKey : NavKey

/** The player sheet, over the night detail: the row's event it starts on. */
@Serializable
data class PlayerKey(val nightId: String, val eventId: String) : NavKey
