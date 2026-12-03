package com.dardan.sleepguard.feature.history

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dardan.sleepguard.core.designsystem.Radii
import com.dardan.sleepguard.core.designsystem.ScoreBadge
import com.dardan.sleepguard.core.designsystem.SleepGuardTheme
import com.dardan.sleepguard.core.designsystem.Spacing
import com.dardan.sleepguard.core.designsystem.hoursAndMinutes
import com.dardan.sleepguard.core.domain.model.NightSummary
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

/**
 * One night: date, length, events, score. Tapping opens it; a long press, or
 * the accessibility action, asks to delete it.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun NightCard(night: NightSummary, zone: ZoneId, onOpen: () -> Unit, onDeleteRequested: () -> Unit) {
    val palette = SleepGuardTheme.palette
    val deleteLabel = stringResource(R.string.history_action_delete)
    val locale = LocalConfiguration.current.locales[0]
    val dateFormat = remember(locale) { DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM).withLocale(locale) }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(palette.bgCard, Radii.card)
            .combinedClickable(onClick = onOpen, onLongClick = onDeleteRequested, onLongClickLabel = deleteLabel)
            .semantics(mergeDescendants = true) {
                customActions = listOf(CustomAccessibilityAction(deleteLabel) { onDeleteRequested().let { true } })
            }
            .padding(horizontal = Spacing.m, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Spacing.m)
    ) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                dateFormat.format(night.start.atZone(zone)),
                color = palette.textPrimary,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                stringResource(
                    R.string.history_night_details,
                    hoursAndMinutes(night.duration),
                    pluralStringResource(R.plurals.history_events, night.eventCount, night.eventCount)
                ),
                color = palette.textSecondary,
                fontSize = 13.sp
            )
        }
        ScoreBadge(score = night.score, size = 40.dp)
    }
}
