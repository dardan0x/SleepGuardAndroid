package com.dardan.sleepguard.feature.history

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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.dardan.sleepguard.core.designsystem.MessageState
import com.dardan.sleepguard.core.designsystem.SleepGuardTheme
import com.dardan.sleepguard.core.designsystem.Spacing
import com.dardan.sleepguard.core.domain.model.NightId
import com.dardan.sleepguard.core.domain.model.NightSummary
import java.time.ZoneId
import java.time.format.DateTimeFormatter

/** What History asks for. The app maps [onOpenNight] to navigation; the rest go to the ViewModel. */
internal class HistoryActions(
    val onOpenNight: (NightId) -> Unit,
    val onDeleteRequested: (NightSummary) -> Unit,
    val onDeleteConfirmed: (NightSummary) -> Unit,
    val onAlertDismissed: () -> Unit
)

/** The list of nights by month, or its loading and empty states, and the alert that is due. */
@Composable
internal fun HistoryScreen(state: HistoryUiState, actions: HistoryActions, zone: ZoneId = ZoneId.systemDefault()) {
    Column(Modifier.fillMaxSize()) {
        Text(
            stringResource(R.string.history_title),
            color = SleepGuardTheme.palette.textPrimary,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = Spacing.m, vertical = Spacing.s).semantics { heading() }
        )
        when (val content = state.content) {
            HistoryUiState.Content.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }

            HistoryUiState.Content.Empty -> MessageState(
                title = stringResource(R.string.history_empty_title),
                message = stringResource(R.string.history_empty_message)
            )

            is HistoryUiState.Content.Loaded -> NightsList(content.nights, actions, zone)
        }
    }
    state.alert?.let { HistoryAlertDialog(it, actions) }
}

@Composable
private fun NightsList(nights: List<NightSummary>, actions: HistoryActions, zone: ZoneId) {
    val items = remember(nights, zone) { historyItems(nights, zone) }
    val locale = LocalConfiguration.current.locales[0]
    val monthFormat = remember(locale) { DateTimeFormatter.ofPattern("LLLL yyyy", locale) }
    LazyColumn(
        contentPadding = PaddingValues(Spacing.m),
        verticalArrangement = Arrangement.spacedBy(Spacing.s)
    ) {
        items(items, key = { it.key }) { item ->
            when (item) {
                is HistoryItem.Month -> Text(
                    monthFormat.format(item.month).uppercase(locale),
                    color = SleepGuardTheme.palette.textTertiary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(top = Spacing.s).semantics { heading() }
                )

                is HistoryItem.Night -> NightCard(
                    night = item.summary,
                    zone = zone,
                    onOpen = { actions.onOpenNight(item.summary.id) },
                    onDeleteRequested = { actions.onDeleteRequested(item.summary) }
                )
            }
        }
    }
}
