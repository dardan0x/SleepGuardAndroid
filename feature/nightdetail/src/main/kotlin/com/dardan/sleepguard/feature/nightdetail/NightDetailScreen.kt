package com.dardan.sleepguard.feature.nightdetail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.dardan.sleepguard.core.designsystem.MessageAction
import com.dardan.sleepguard.core.designsystem.MessageState
import com.dardan.sleepguard.core.designsystem.SleepGuardTheme
import com.dardan.sleepguard.core.designsystem.Spacing
import com.dardan.sleepguard.core.domain.rules.EventFilter
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

/** One night: score and stats, then its events under a filter; or loading, not found, or an error. */
@Composable
internal fun NightDetailScreen(
    state: NightDetailUiState,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    onFilterSelected: (EventFilter) -> Unit,
    zone: ZoneId = ZoneId.systemDefault()
) {
    val locale = LocalConfiguration.current.locales[0]
    val dateFormat = remember(locale) { DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM).withLocale(locale) }
    Column(Modifier.fillMaxSize()) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = Spacing.s)) {
            TextButton(onClick = onBack) { Text(stringResource(R.string.nightdetail_back)) }
            if (state is NightDetailUiState.Loaded) {
                Text(
                    dateFormat.format(state.summary.start.atZone(zone)),
                    color = SleepGuardTheme.palette.textPrimary,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.semantics { heading() }
                )
            }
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

            is NightDetailUiState.Loaded -> LoadedNight(state, onFilterSelected, zone)
        }
    }
}

@Composable
private fun LoadedNight(state: NightDetailUiState.Loaded, onFilterSelected: (EventFilter) -> Unit, zone: ZoneId) {
    LazyColumn(
        contentPadding = PaddingValues(Spacing.l),
        verticalArrangement = Arrangement.spacedBy(Spacing.s)
    ) {
        item { NightDetailHeader(state) }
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
        items(state.rows, key = { it.id.value }) { row -> EventRow(row, zone) }
    }
}
