package com.dardan.sleepguard.core.designsystem

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private const val DAYS_IN_WEEK = 7

/**
 * Month title with previous and next, and Today when [onToday] is given. With large text, the
 * buttons move under the title rather than break a word of it.
 */
@Composable
public fun MonthHeader(title: String, onPrevious: () -> Unit, onNext: () -> Unit, onToday: (() -> Unit)? = null) {
    val palette = SleepGuardTheme.palette
    FlowRow(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.End,
        itemVerticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            title,
            color = palette.textPrimary,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.weight(1f).semantics { heading() }
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (onToday != null) TextButton(onClick = onToday) { Text(stringResource(R.string.designsystem_today)) }
            ArrowButton("‹", stringResource(R.string.designsystem_previous_month), onPrevious)
            ArrowButton("›", stringResource(R.string.designsystem_next_month), onNext)
        }
    }
}

@Composable
private fun ArrowButton(glyph: String, label: String, onClick: () -> Unit) {
    TextButton(onClick = onClick, modifier = Modifier.clearAndSetSemantics { contentDescription = label }) {
        Text(glyph, color = SleepGuardTheme.palette.textSecondary, fontSize = 22.sp, fontWeight = FontWeight.SemiBold)
    }
}

/** One cell of a [MonthGrid]. [dot] marks a night, in its loudness colour. */
public data class MonthGridDay(
    val number: String,
    val isInMonth: Boolean,
    val isSelected: Boolean,
    val dot: Color?,
    /** What TalkBack reads: "Monday, November 16, loud snoring". */
    val description: String
)

/**
 * Weekday initials over weeks of days ([days] is a multiple of 7). A day with a
 * night sits on a card; the selected day is filled with the accent.
 */
@Composable
public fun MonthGrid(weekdays: List<String>, days: List<MonthGridDay>, onSelect: (Int) -> Unit) {
    val palette = SleepGuardTheme.palette
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.s)) {
        Row(Modifier.clearAndSetSemantics {}) {
            weekdays.forEach {
                Text(
                    it,
                    color = palette.textTertiary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f)
                )
            }
        }
        days.chunked(DAYS_IN_WEEK).forEachIndexed { week, row ->
            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.s)) {
                row.forEachIndexed { index, day ->
                    DayCell(day, Modifier.weight(1f)) { onSelect(week * DAYS_IN_WEEK + index) }
                }
            }
        }
    }
}

@Composable
private fun DayCell(day: MonthGridDay, modifier: Modifier, onClick: () -> Unit) {
    val palette = SleepGuardTheme.palette
    val background = when {
        day.isSelected -> palette.accent
        day.dot != null -> palette.bgCard
        else -> Color.Transparent
    }
    val number = when {
        day.isSelected -> palette.textPrimary
        day.isInMonth -> palette.textPrimary
        else -> palette.textTertiary.copy(alpha = 0.5f)
    }
    Column(
        modifier = modifier
            .defaultMinSize(minHeight = 52.dp)
            .background(background, Radii.small)
            .selectable(selected = day.isSelected, onClick = onClick)
            .semantics { contentDescription = day.description },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Spacing.xs, Alignment.CenterVertically)
    ) {
        // The cell's description says the day; the number alone would be read twice.
        Text(
            day.number,
            color = number,
            fontSize = 15.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.clearAndSetSemantics {}
        )
        val dot = if (day.isSelected && day.dot != null) palette.textPrimary else day.dot
        Spacer(Modifier.size(5.dp).background(dot ?: Color.Transparent, CircleShape))
    }
}
