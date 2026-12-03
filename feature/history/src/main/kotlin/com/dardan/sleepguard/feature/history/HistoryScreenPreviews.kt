package com.dardan.sleepguard.feature.history

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.dardan.sleepguard.core.designsystem.SleepGuardPalette
import com.dardan.sleepguard.core.designsystem.SleepGuardTheme
import com.dardan.sleepguard.core.domain.model.NightId
import com.dardan.sleepguard.core.domain.model.NightSummary
import java.time.Instant
import java.time.ZoneOffset
import kotlin.time.Duration.Companion.minutes

private val previewNights = listOf(
    NightSummary(
        NightId("b"),
        Instant.parse("2026-12-02T22:40:00Z"),
        Instant.parse("2026-12-03T06:52:00Z"),
        84,
        22.minutes,
        5
    ),
    NightSummary(
        NightId("a"),
        Instant.parse("2026-11-30T23:10:00Z"),
        Instant.parse("2026-12-01T05:05:00Z"),
        46,
        95.minutes,
        17
    )
)

private val noActions = HistoryActions({}, {}, {}, {})

@Composable
private fun PreviewFrame(state: HistoryUiState) {
    SleepGuardTheme(SleepGuardPalette) {
        Box(Modifier.background(SleepGuardTheme.palette.bgPrimary)) {
            HistoryScreen(state, noActions, ZoneOffset.UTC)
        }
    }
}

@Preview
@Composable
private fun LoadingPreview() = PreviewFrame(HistoryUiState(HistoryUiState.Content.Loading))

@Preview
@Composable
private fun EmptyPreview() = PreviewFrame(HistoryUiState(HistoryUiState.Content.Empty))

@Preview
@Composable
private fun LoadedPreview() = PreviewFrame(HistoryUiState(HistoryUiState.Content.Loaded(previewNights)))

@Preview
@Composable
private fun ConfirmDeletePreview() = PreviewFrame(
    HistoryUiState(HistoryUiState.Content.Loaded(previewNights), HistoryAlert.ConfirmDelete(previewNights.first()))
)
