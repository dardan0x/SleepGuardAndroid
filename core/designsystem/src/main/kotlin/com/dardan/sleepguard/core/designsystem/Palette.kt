package com.dardan.sleepguard.core.designsystem

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

/**
 * A brand's colours. Every brand states every one: there are no defaults, so a
 * brand can't forget a colour. [SleepGuardPalette] is SleepGuard's; another
 * brand usually copies it and changes its identity colours.
 */
@Immutable
public data class Palette(
    val bgPrimary: Color,
    val bgCard: Color,
    val bgElevated: Color,
    val accent: Color,
    val destructive: Color,
    val border: Color,
    val scoreGreen: Color,
    val scoreAmber: Color,
    val scoreRed: Color,
    val snoreQuiet: Color,
    val snoreLight: Color,
    val snoreLoud: Color,
    val snoreEpic: Color,
    val sleepTalking: Color,
    val noise: Color,
    val stageDeep: Color,
    val stageLight: Color,
    val stageRem: Color,
    val stageAwake: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textTertiary: Color
) {
    /** Score bands: 80 and above good, 50–79 fair, below 50 poor. */
    public fun scoreColor(score: Int): Color = when {
        score >= GOOD_SCORE -> scoreGreen
        score >= FAIR_SCORE -> scoreAmber
        else -> scoreRed
    }

    private companion object {
        const val GOOD_SCORE = 80
        const val FAIR_SCORE = 50
    }
}

/** SleepGuard's colours, from its design file: the iOS app's `Theme.sleepGuard`. */
public val SleepGuardPalette: Palette = Palette(
    bgPrimary = Color(0xFF000000),
    bgCard = Color(0xFF22232B),
    bgElevated = Color(0xFF3A3A3C),
    accent = Color(0xFF5E9CFF),
    destructive = Color(0xFFFF453A),
    border = Color(0xFF38383A),
    scoreGreen = Color(0xFF30D158),
    scoreAmber = Color(0xFFFF9F0A),
    scoreRed = Color(0xFFFF453A),
    snoreQuiet = Color(0xFF8E8E93),
    snoreLight = Color(0xFFFF9F0A),
    snoreLoud = Color(0xFFFF453A),
    snoreEpic = Color(0xFFFF2D55),
    sleepTalking = Color(0xFFBF5AF2),
    noise = Color(0xFFFF9F0A),
    stageDeep = Color(0xFF5E5CE6),
    stageLight = Color(0xFF0A84FF),
    stageRem = Color(0xFF64D2FF),
    stageAwake = Color(0xFFFFD60A),
    textPrimary = Color(0xFFFFFFFF),
    textSecondary = Color(0xFFABABAB),
    textTertiary = Color(0xFF8E8E93)
)
