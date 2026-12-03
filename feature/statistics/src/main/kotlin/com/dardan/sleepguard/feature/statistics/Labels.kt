package com.dardan.sleepguard.feature.statistics

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dardan.sleepguard.core.designsystem.SleepGuardTheme
import com.dardan.sleepguard.core.designsystem.Spacing

/** A section's small capitals label: "AVG SNORING". */
@Composable
internal fun SmallCaps(text: String, modifier: Modifier = Modifier) {
    Text(
        text,
        color = SleepGuardTheme.palette.textTertiary,
        fontSize = 11.sp,
        fontWeight = FontWeight.SemiBold,
        modifier = modifier
    )
}

/** [label] over a large [value] and its [unit]; read as one element. */
@Composable
internal fun BigNumber(label: String, value: String, unit: String, modifier: Modifier = Modifier) {
    val palette = SleepGuardTheme.palette
    Column(modifier.semantics(mergeDescendants = true) {}, verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
        SmallCaps(label)
        Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(value, color = palette.textPrimary, fontSize = 36.sp, fontWeight = FontWeight.Bold)
            Text(unit, color = palette.textSecondary, fontSize = 14.sp)
        }
    }
}
