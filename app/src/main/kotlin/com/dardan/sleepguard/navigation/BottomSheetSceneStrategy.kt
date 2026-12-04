package com.dardan.sleepguard.navigation

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetValue
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.scene.OverlayScene
import androidx.navigation3.scene.Scene
import androidx.navigation3.scene.SceneStrategy
import androidx.navigation3.scene.SceneStrategyScope
import com.dardan.sleepguard.core.designsystem.SleepGuardTheme

/**
 * Shows an entry marked [bottomSheet] as a modal sheet over the entries below it
 * (Navigation 3's bottom-sheet recipe). Dismissing the sheet is Back.
 */
class BottomSheetSceneStrategy<T : Any> : SceneStrategy<T> {
    override fun SceneStrategyScope<T>.calculateScene(entries: List<NavEntry<T>>): Scene<T>? {
        val last = entries.lastOrNull()?.takeIf { it.metadata[KEY] == true } ?: return null
        return SheetScene(
            key = last.contentKey,
            entry = last,
            previousEntries = entries.dropLast(1),
            overlaidEntries = entries.dropLast(1),
            onBack = onBack
        )
    }

    companion object {
        private const val KEY = "bottomSheet"

        /** Marks an entry as a sheet. */
        fun bottomSheet(): Map<String, Any> = mapOf(KEY to true)
    }
}

private class SheetScene<T : Any>(
    override val key: Any,
    private val entry: NavEntry<T>,
    override val previousEntries: List<NavEntry<T>>,
    override val overlaidEntries: List<NavEntry<T>>,
    private val onBack: () -> Unit
) : OverlayScene<T> {
    override val entries: List<NavEntry<T>> = listOf(entry)

    // The same sheet over the same entries is the same scene, whatever Back does.
    override fun equals(other: Any?): Boolean = other is SheetScene<*> &&
        key == other.key && entry == other.entry && previousEntries == other.previousEntries

    override fun hashCode(): Int = (key.hashCode() * HASH + entry.hashCode()) * HASH + previousEntries.hashCode()

    @OptIn(ExperimentalMaterial3Api::class)
    override val content: @Composable () -> Unit = {
        ModalBottomSheet(
            onDismissRequest = onBack,
            // Opens fully; no half-open stop.
            sheetState = rememberBottomSheetState(SheetValue.Hidden, setOf(SheetValue.Hidden, SheetValue.Expanded)),
            containerColor = SleepGuardTheme.palette.bgPrimary
        ) {
            entry.Content()
        }
    }
}

private const val HASH = 31
