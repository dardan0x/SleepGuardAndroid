package com.dardan.sleepguard.feature.recording

import androidx.annotation.StringRes
import com.dardan.sleepguard.core.domain.interrupter.SnoreInterrupterMode

/** "Off", "Always", "5 seconds", … */
@StringRes
internal fun SnoreInterrupterMode.label(): Int = when (this) {
    SnoreInterrupterMode.NEVER -> R.string.interrupter_mode_never
    SnoreInterrupterMode.ALWAYS -> R.string.interrupter_mode_always
    SnoreInterrupterMode.FIVE_SECONDS -> R.string.interrupter_mode_five_seconds
    SnoreInterrupterMode.FIFTEEN_SECONDS -> R.string.interrupter_mode_fifteen_seconds
    SnoreInterrupterMode.THIRTY_SECONDS -> R.string.interrupter_mode_thirty_seconds
    SnoreInterrupterMode.SIXTY_SECONDS -> R.string.interrupter_mode_sixty_seconds
}

/** A built-in melody's translated name, by its id (SleepGuard's `Melody.name`); a stranger is "Melody". */
@StringRes
internal fun melodyName(id: Int): Int = builtInNames.getOrNull(id - 1) ?: R.string.melody_default

/** In id order, from 1 ([com.dardan.sleepguard.core.domain.interrupter.Melody.builtIn]). */
private val builtInNames = listOf(
    R.string.melody_funny_alarm,
    R.string.melody_clapping,
    R.string.melody_snare_clap,
    R.string.melody_bird_chittering,
    R.string.melody_cute_cat_meow,
    R.string.melody_attention_chime,
    R.string.melody_baby_stop_female,
    R.string.melody_baby_stop_male,
    R.string.melody_acoustic_guitar,
    R.string.melody_squeaky_toy,
    R.string.melody_funny_cartoon
)
