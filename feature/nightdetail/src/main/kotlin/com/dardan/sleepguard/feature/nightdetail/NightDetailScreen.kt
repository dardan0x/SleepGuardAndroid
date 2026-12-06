package com.dardan.sleepguard.feature.nightdetail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.dardan.sleepguard.core.designsystem.BackBar
import com.dardan.sleepguard.core.designsystem.MessageAction
import com.dardan.sleepguard.core.designsystem.MessageState
import com.dardan.sleepguard.core.designsystem.SleepGuardTheme
import com.dardan.sleepguard.core.designsystem.Spacing
import com.dardan.sleepguard.core.domain.model.NightEventId
import com.dardan.sleepguard.core.domain.rules.EventFilter
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

/**
 * One night: score and stats, then its events under a filter; or loading, not found, or an error.
 * Loaded, the top bar offers the PDF report and each row with a clip offers Share.
 */
@Composable
internal fun NightDetailScreen(
    state: NightDetailUiState,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    onFilterSelected: (EventFilter) -> Unit,
    onPlayEvent: (NightEventId) -> Unit = {},
    zone: ZoneId = ZoneId.systemDefault(),
    onExportReport: () -> Unit = {},
    onShareClip: (NightEventId) -> Unit = {},
    onAlertDismissed: () -> Unit = {}
) {
    val locale = LocalConfiguration.current.locales[0]
    val dateFormat = remember(locale) { DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM).withLocale(locale) }
    val loaded = state as? NightDetailUiState.Loaded
    Column(Modifier.fillMaxSize()) {
        BackBar(
            title = loaded?.let { dateFormat.format(it.summary.start.atZone(zone)) },
            onBack = onBack
        ) {
            if (loaded != null) ReportButton(loaded.isMakingReport, onExportReport)
        }
        when (state) {
            NightDetailUiState.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }

            NightDetailUiState.NotFound -> MessageState(
                title = stringResource(R.string.nightdetail_not_found_title),
                message = stringResource(R.string.nightdetail_not_found_message)
            )

            NightDetailUiState.Error -> MessageState(
                title = stringResource(R.string.nightdetail_error_title),
                message = stringResource(R.string.nightdetail_error_message),
                action = MessageAction(stringResource(R.string.nightdetail_try_again), onRetry)
            )

            is NightDetailUiState.Loaded -> LoadedNight(state, onFilterSelected, onPlayEvent, onShareClip, zone)
        }
    }
    loaded?.alert?.let { NightDetailAlertDialog(it, onAlertDismissed) }
}

@Composable
private fun LoadedNight(
    state: NightDetailUiState.Loaded,
    onFilterSelected: (EventFilter) -> Unit,
    onPlayEvent: (NightEventId) -> Unit,
    onShareClip: (NightEventId) -> Unit,
    zone: ZoneId
) {
    var isStagesSheetShown by rememberSaveable { mutableStateOf(false) }
    LazyColumn(
        contentPadding = PaddingValues(Spacing.l),
        verticalArrangement = Arrangement.spacedBy(Spacing.s)
    ) {
        item { NightDetailHeader(state) }
        state.stages?.let { card ->
            item { SleepStagesSection(card, zone, onInfo = { isStagesSheetShown = true }) }
        }
        if (state.filters.isNotEmpty()) {
            item { EventFilterChips(state.filters, state.filter, onFilterSelected) }
        }
        item {
            Text(
                stringResource(state.filter.listTitle, state.rows.size),
                color = SleepGuardTheme.palette.textTertiary,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(top = Spacing.m).semantics { heading() }
            )
        }
        items(state.rows, key = { it.id.value }) { row ->
            val share = if (row.id in state.clips) ({ onShareClip(row.id) }) else null
            EventRow(row, zone, onPlay = { onPlayEvent(row.id) }, onShare = share)
        }
    }
    val stages = state.stages
    if (isStagesSheetShown && stages != null) {
        SleepStagesSheet(stages, onClose = { isStagesSheetShown = false })
    }
}
