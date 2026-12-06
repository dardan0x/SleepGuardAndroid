package com.dardan.sleepguard.core.designsystem

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * A count over its label, centred, for a row of three: a dot of [accent], the value, the label.
 * Read as one element: "2, Loud nights". The label stays on one line, shrinking when large text would
 * not fit a third of a narrow screen ("LOUD NIGHTS").
 */
@Composable
public fun CenteredStatTile(label: String, value: String, accent: Color, modifier: Modifier = Modifier) {
    val palette = SleepGuardTheme.palette
    Column(
        modifier = modifier
            .background(palette.bgCard, Radii.small)
            .padding(vertical = 10.dp, horizontal = Spacing.xs)
            .semantics(mergeDescendants = true) {},
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Spacing.xs)
    ) {
        Spacer(Modifier.size(8.dp).background(accent, CircleShape))
        Text(value, color = palette.textPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Text(
            label,
            color = palette.textTertiary,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 0.5.sp,
            maxLines = 1,
            softWrap = false,
            autoSize = TextAutoSize.StepBased(minFontSize = LABEL_MIN_SIZE.sp, maxFontSize = LABEL_SIZE.sp)
        )
    }
}

private const val LABEL_SIZE = 10
private const val LABEL_MIN_SIZE = 6
