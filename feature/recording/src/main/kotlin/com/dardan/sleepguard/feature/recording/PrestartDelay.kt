package com.dardan.sleepguard.feature.recording

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dardan.sleepguard.core.designsystem.Radii
import com.dardan.sleepguard.core.designsystem.SleepGuardTheme
import com.dardan.sleepguard.core.designsystem.Spacing
import com.dardan.sleepguard.core.domain.recording.RecordingDelay

/** One choice per [RecordingDelay.options], the chosen one filled. */
@Composable
internal fun DelayOptions(minutes: Int, onSelect: (Int) -> Unit) {
    val palette = SleepGuardTheme.palette
    Column(
        Modifier.fillMaxWidth().background(palette.bgCard, Radii.card).padding(Spacing.m),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            stringResource(R.string.recording_prestart_delay_label),
            color = palette.textPrimary,
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold
        )
        // One row as on iOS; with large text on a narrow screen, the options that don't fit wrap.
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(Spacing.s),
            verticalArrangement = Arrangement.spacedBy(Spacing.s)
        ) {
            for (option in RecordingDelay.options) {
                val selected = option == minutes
                Box(
                    Modifier.weight(1f)
                        .heightIn(min = 48.dp)
                        .background(if (selected) palette.accent else palette.bgElevated, Radii.small)
                        .selectable(selected = selected, role = Role.RadioButton) { onSelect(option) },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        delayLabel(option),
                        color = if (selected) palette.textPrimary else palette.textSecondary,
                        fontSize = 15.sp,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                        softWrap = false,
                        modifier = Modifier.padding(horizontal = Spacing.s)
                    )
                }
            }
        }
    }
}

/** "Off", "15m", "1h". */
@Composable
private fun delayLabel(minutes: Int): String = when {
    minutes <= 0 -> stringResource(R.string.recording_prestart_delay_off)

    minutes % MINUTES_PER_HOUR == 0 -> stringResource(
        R.string.recording_prestart_delay_hours,
        minutes / MINUTES_PER_HOUR
    )

    else -> stringResource(R.string.recording_prestart_delay_minutes, minutes)
}

private const val MINUTES_PER_HOUR = 60
