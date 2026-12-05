package com.dardan.sleepguard.feature.nightdetail

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.dardan.sleepguard.core.designsystem.SleepGuardPalette
import com.dardan.sleepguard.core.designsystem.SleepGuardTheme
import com.dardan.sleepguard.core.designsystem.Spacing
import com.dardan.sleepguard.core.domain.model.SleepStage
import com.dardan.sleepguard.core.domain.model.SleepStageSegment
import com.dardan.sleepguard.core.domain.rules.SleepScoreConfig
import java.time.Instant
import java.time.ZoneOffset
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes

/** A restless 8-hour night from 23:00 UTC: cycles of light, deep, light and REM, with awakenings. */
internal val previewStagesCard: SleepStagesCard? = run {
    val cycle = listOf(
        SleepStage.LIGHT to 30,
        SleepStage.DEEP to 25,
        SleepStage.LIGHT to 20,
        SleepStage.REM to 15,
        SleepStage.AWAKE to 6
    )
    var offset = 0.minutes
    val segments = List(5) { cycle }.flatten().map { (stage, minutes) ->
        SleepStageSegment(stage, offset, minutes.minutes).also { offset += minutes.minutes }
    }
    sleepStagesCard(segments, Instant.parse("2026-12-02T23:00:00Z"), 8.hours, SleepScoreConfig.Default)
}

@Composable
private fun StagesFrame(content: @Composable () -> Unit) {
    SleepGuardTheme(SleepGuardPalette) {
        Box(Modifier.background(SleepGuardTheme.palette.bgPrimary).padding(Spacing.l)) { content() }
    }
}

@Preview
@Composable
private fun SleepStagesSectionPreview() = StagesFrame {
    previewStagesCard?.let { SleepStagesSection(it, ZoneOffset.UTC, onInfo = {}) }
}

@Preview(heightDp = 1400)
@Composable
private fun SleepStagesSheetPreview() = StagesFrame {
    previewStagesCard?.let { SleepStagesSheetContent(it, onClose = {}) }
}
