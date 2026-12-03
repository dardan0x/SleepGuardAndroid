package com.dardan.sleepguard.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

/*
 * The app's destinations. Saved with the back stack, so they carry ids and plain
 * values only; a destination loads its own data (navigation.md).
 */

@Serializable
data object HistoryKey : NavKey

@Serializable
data class NightDetailKey(val nightId: String) : NavKey
