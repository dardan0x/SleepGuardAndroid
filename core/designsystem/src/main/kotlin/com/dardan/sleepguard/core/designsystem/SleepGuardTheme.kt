package com.dardan.sleepguard.core.designsystem

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp

private val LocalPalette = staticCompositionLocalOf { SleepGuardPalette }

/**
 * The brand's theme: a dark Material theme built from [palette], with the
 * palette itself available to components as [SleepGuardTheme.palette], and text whose line height
 * follows its size.
 */
@Composable
public fun SleepGuardTheme(palette: Palette, content: @Composable () -> Unit) {
    val colors = darkColorScheme(
        primary = palette.accent,
        onPrimary = palette.textPrimary,
        background = palette.bgPrimary,
        onBackground = palette.textPrimary,
        surface = palette.bgCard,
        onSurface = palette.textPrimary,
        surfaceVariant = palette.bgElevated,
        onSurfaceVariant = palette.textSecondary,
        surfaceContainerHigh = palette.bgCard,
        error = palette.destructive,
        outline = palette.border
    )
    CompositionLocalProvider(LocalPalette provides palette) {
        MaterialTheme(colorScheme = colors) {
            // Text sets its own size; Material's body style would keep a 24 sp line whatever that size,
            // loose under small text and overlapping when large text wraps. The font's own line height
            // follows the size, as on iOS.
            // Provided, not merged: merging keeps a line height the new style leaves unspecified.
            CompositionLocalProvider(
                LocalTextStyle provides LocalTextStyle.current.copy(lineHeight = TextUnit.Unspecified),
                content = content
            )
        }
    }
}

/** The current brand's tokens. */
public object SleepGuardTheme {
    public val palette: Palette
        @Composable @ReadOnlyComposable
        get() = LocalPalette.current
}

/** Spacing, in dp, as the design file uses it. */
public object Spacing {
    public val xs: androidx.compose.ui.unit.Dp = 4.dp
    public val s: androidx.compose.ui.unit.Dp = 8.dp
    public val m: androidx.compose.ui.unit.Dp = 16.dp
    public val l: androidx.compose.ui.unit.Dp = 20.dp
    public val xl: androidx.compose.ui.unit.Dp = 24.dp
}

/** Corner radii. */
public object Radii {
    public val card: RoundedCornerShape = RoundedCornerShape(16.dp)
    public val small: RoundedCornerShape = RoundedCornerShape(12.dp)
}
