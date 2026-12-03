package com.dardan.sleepguard.feature.statistics

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import com.dardan.sleepguard.core.designsystem.Palette
import com.dardan.sleepguard.core.designsystem.SleepGuardTheme
import com.dardan.sleepguard.core.domain.model.SnoreIntensity

/** Snoring's colour at [intensity]. */
internal fun Palette.snoringColor(intensity: SnoreIntensity): Color = when (intensity) {
    SnoreIntensity.QUIET -> snoreQuiet
    SnoreIntensity.LIGHT -> snoreLight
    SnoreIntensity.LOUD -> snoreLoud
    SnoreIntensity.EPIC -> snoreEpic
}

/** A night's or day's loudest snoring, in words; quiet without events. */
@get:StringRes
internal val SnoreIntensity?.loudness: Int
    get() = when (this) {
        SnoreIntensity.EPIC -> R.string.statistics_epic_snoring
        SnoreIntensity.LOUD -> R.string.statistics_loud_snoring
        SnoreIntensity.LIGHT -> R.string.statistics_light_snoring
        SnoreIntensity.QUIET, null -> R.string.statistics_quiet
    }

/** The key under snoring charts: quiet, light, loud. */
@Composable
internal fun snoringLegend(): List<Pair<Color, String>> {
    val palette = SleepGuardTheme.palette
    return listOf(
        palette.snoringColor(SnoreIntensity.QUIET) to stringResource(R.string.statistics_quiet),
        palette.snoringColor(SnoreIntensity.LIGHT) to stringResource(R.string.statistics_light),
        palette.snoringColor(SnoreIntensity.LOUD) to stringResource(R.string.statistics_loud)
    )
}
