package com.dardan.sleepguard.core.designsystem

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

/** One day of a [WeekStrip]: "MON", "9", a dot in [dot]'s colour (none without a night). */
public data class WeekStripDay(
    val weekday: String,
    val day: String,
    val dot: Color?,
    val isToday: Boolean,
    /** What TalkBack reads for the day: "Monday 9, light snoring". */
    val description: String
)

/**
 * Seven days in a row, today highlighted. Each day reads as one element. Its text grows with the
 * text size up to [MAX_TEXT_SCALE], so "WED" still fits a seventh of a narrow screen.
 */
@Composable
public fun WeekStrip(days: List<WeekStripDay>, modifier: Modifier = Modifier) {
    val palette = SleepGuardTheme.palette
    Row(modifier.fillMaxWidth().padding(horizontal = Spacing.s, vertical = Spacing.xs)) {
        days.forEach { day ->
            Column(
                modifier = Modifier
                    .weight(1f)
                    .background(if (day.isToday) palette.bgCard else Color.Transparent, Radii.small)
                    .padding(vertical = Spacing.s)
                    .clearAndSetSemantics {
                        contentDescription = day.description
                        selected = day.isToday
                    },
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(Spacing.xs)
            ) {
                Text(
                    day.weekday,
                    color = if (day.isToday) palette.textPrimary else palette.textTertiary,
                    fontSize = cappedTextSize(WEEKDAY_SIZE, MAX_TEXT_SCALE),
                    fontWeight = FontWeight.Medium,
                    maxLines = 1
                )
                Text(
                    day.day,
                    color = if (day.isToday) palette.textPrimary else palette.textSecondary,
                    fontSize = cappedTextSize(DAY_SIZE, MAX_TEXT_SCALE),
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1
                )
                Spacer(Modifier.size(4.dp).background(day.dot ?: Color.Transparent, CircleShape))
            }
        }
    }
}

private const val WEEKDAY_SIZE = 10f
private const val DAY_SIZE = 18f
private const val MAX_TEXT_SCALE = 1.5f
