package com.dardan.sleepguard.feature.nightdetail

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.dardan.sleepguard.core.designsystem.SleepGuardPalette
import com.dardan.sleepguard.core.designsystem.SleepGuardTheme
import com.dardan.sleepguard.core.domain.model.NightEventId
import com.dardan.sleepguard.core.domain.model.NightId
import com.dardan.sleepguard.core.domain.model.NightSummary
import com.dardan.sleepguard.core.domain.model.SnoreIntensity
import com.dardan.sleepguard.core.domain.model.SoundCategory
import com.dardan.sleepguard.core.domain.rules.EventFilter
import com.dardan.sleepguard.core.domain.rules.EventListRow
import java.time.Instant
import java.time.ZoneOffset
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds

private val start = Instant.parse("2026-12-02T23:00:00Z")

private val previewLoaded = NightDetailUiState.Loaded(
    summary = NightSummary(NightId("n"), start, start.plusSeconds(8 * 3600), 81, 42.minutes, 6),
    duration = 8.hours,
    disturbances = 2,
    filters = EventFilter.entries,
    filter = EventFilter.ALL,
    rows = listOf(
        EventListRow(
            NightEventId("a"),
            start.plusSeconds(1800),
            150.seconds,
            SoundCategory.SNORING,
            SnoreIntensity.LOUD
        ),
        EventListRow(
            NightEventId("b"),
            start.plusSeconds(7200),
            12.seconds,
            SoundCategory.SLEEP_TALKING,
            SnoreIntensity.QUIET
        ),
        EventListRow(
            NightEventId("c"),
            start.plusSeconds(9000),
            4.seconds,
            SoundCategory.COUGHING,
            SnoreIntensity.QUIET
        )
    )
)

@Composable
private fun PreviewFrame(state: NightDetailUiState) {
    SleepGuardTheme(SleepGuardPalette) {
        Box(Modifier.background(SleepGuardTheme.palette.bgPrimary)) {
            NightDetailScreen(state, onBack = {}, onRetry = {}, onFilterSelected = {}, zone = ZoneOffset.UTC)
        }
    }
}

@Preview
@Composable
private fun LoadingPreview() = PreviewFrame(NightDetailUiState.Loading)

@Preview
@Composable
private fun LoadedPreview() = PreviewFrame(previewLoaded)

@Preview
@Composable
private fun NotFoundPreview() = PreviewFrame(NightDetailUiState.NotFound)

@Preview
@Composable
private fun ErrorPreview() = PreviewFrame(NightDetailUiState.Error)
