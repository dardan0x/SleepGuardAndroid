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
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** A titled value on a card, marked by a dot of [accent]. Read as one element: "Duration, 8:00:00". */
@Composable
public fun StatCard(
    title: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier,
    valueColor: Color = SleepGuardTheme.palette.textPrimary
) {
    val palette = SleepGuardTheme.palette
    Column(
        modifier = modifier
            .background(palette.bgCard, Radii.small)
            .padding(Spacing.m)
            .semantics(mergeDescendants = true) {},
        verticalArrangement = Arrangement.spacedBy(Spacing.xs)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Spacer(Modifier.size(8.dp).background(accent, CircleShape))
            Spacer(Modifier.size(Spacing.s))
            Text(title, color = palette.textSecondary, fontSize = 12.sp, fontWeight = FontWeight.Medium)
        }
        Text(
            value,
            color = valueColor,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.fillMaxWidth()
        )
    }
}
