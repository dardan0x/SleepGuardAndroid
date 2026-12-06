package com.dardan.sleepguard.core.designsystem

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp

/**
 * [size] sp that grows with the text size only up to [maxScale]: for labels in a row of fixed
 * slots (the tab bar, the seven days of a week), where larger text would break a word. Every label
 * of the row takes the same size.
 */
@Composable
@ReadOnlyComposable
public fun cappedTextSize(size: Float, maxScale: Float): TextUnit =
    with(LocalDensity.current) { (size * fontScale.coerceAtMost(maxScale)).dp.toSp() }
