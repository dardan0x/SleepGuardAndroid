package com.dardan.sleepguard.feature.nightdetail

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color
import com.dardan.sleepguard.core.designsystem.Palette
import com.dardan.sleepguard.core.designsystem.SleepGuardTheme
import com.dardan.sleepguard.core.domain.model.SleepStage
import com.dardan.sleepguard.core.domain.rules.StageStatus

/** A stage's colour in the brand's palette. */
internal fun Palette.stageColor(stage: SleepStage): Color = when (stage) {
    SleepStage.DEEP -> stageDeep
    SleepStage.LIGHT -> stageLight
    SleepStage.REM -> stageRem
    SleepStage.AWAKE -> stageAwake
}

/** "Deep Sleep", "REM", "Light Sleep", "Awake": the legend's and the stage cards' names. */
@get:StringRes
internal val SleepStage.title: Int
    get() = when (this) {
        SleepStage.AWAKE -> R.string.stages_awake
        SleepStage.REM -> R.string.stages_rem
        SleepStage.LIGHT -> R.string.stages_light_sleep
        SleepStage.DEEP -> R.string.stages_deep_sleep
    }

/** "Deep", "REM", "Light", "Awake": the chart's spoken summary. */
@get:StringRes
internal val SleepStage.shortTitle: Int
    get() = when (this) {
        SleepStage.AWAKE -> R.string.stages_awake
        SleepStage.REM -> R.string.stages_rem
        SleepStage.LIGHT -> R.string.stages_light
        SleepStage.DEEP -> R.string.stages_deep
    }

@get:StringRes
internal val SleepStage.recommendation: Int
    get() = when (this) {
        SleepStage.AWAKE -> R.string.stages_recommended_awake
        SleepStage.REM -> R.string.stages_recommended_rem
        SleepStage.LIGHT -> R.string.stages_recommended_light
        SleepStage.DEEP -> R.string.stages_recommended_deep
    }

@get:StringRes
internal val SleepStage.description: Int
    get() = when (this) {
        SleepStage.AWAKE -> R.string.stages_awake_description
        SleepStage.REM -> R.string.stages_rem_description
        SleepStage.LIGHT -> R.string.stages_light_description
        SleepStage.DEEP -> R.string.stages_deep_description
    }

@get:StringRes
internal val StageStatus.label: Int
    get() = when (this) {
        StageStatus.GOOD -> R.string.stages_status_good
        StageStatus.LOW -> R.string.stages_status_low
        StageStatus.HIGH -> R.string.stages_status_high
    }

internal val StageStatus.color: Color
    @Composable @ReadOnlyComposable
    get() = when (this) {
        StageStatus.GOOD -> SleepGuardTheme.palette.scoreGreen
        StageStatus.LOW -> SleepGuardTheme.palette.scoreAmber
        StageStatus.HIGH -> SleepGuardTheme.palette.scoreRed
    }
