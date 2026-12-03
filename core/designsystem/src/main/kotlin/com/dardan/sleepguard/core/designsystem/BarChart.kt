package com.dardan.sleepguard.core.designsystem

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * One bar. [label] is drawn under it (it may be one letter); [description] and
 * [valueDescription] are what TalkBack reads ("Monday", "81 out of 100").
 */
public data class Bar(
    val label: String,
    val value: Int,
    val color: Color,
    val description: String,
    val valueDescription: String
)

/**
 * Bars side by side, scaled to the largest value, each with its label under it
 * and read as one element. A bar is at least [minBarHeight] tall, so a zero stays visible.
 */
@Composable
public fun BarChart(
    bars: List<Bar>,
    modifier: Modifier = Modifier,
    maxBarHeight: Dp = 42.dp,
    minBarHeight: Dp = 0.dp,
    spacing: Dp = Spacing.s
) {
    val largest = bars.maxOfOrNull { it.value }?.coerceAtLeast(1) ?: 1
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(spacing),
        verticalAlignment = Alignment.Bottom
    ) {
        bars.forEach { bar ->
            Column(
                modifier = Modifier.weight(1f).clearAndSetSemantics {
                    contentDescription = bar.description
                    stateDescription = bar.valueDescription
                },
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                val height = (maxBarHeight * bar.value.coerceAtLeast(0) / largest).coerceAtLeast(minBarHeight)
                Box(Modifier.fillMaxWidth().height(height).background(bar.color, RoundedCornerShape(4.dp)))
                Text(
                    bar.label,
                    color = SleepGuardTheme.palette.textTertiary,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}
