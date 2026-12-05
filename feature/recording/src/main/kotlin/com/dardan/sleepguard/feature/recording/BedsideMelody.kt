package com.dardan.sleepguard.feature.recording

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dardan.sleepguard.core.designsystem.Radii
import com.dardan.sleepguard.core.designsystem.SleepGuardTheme
import com.dardan.sleepguard.core.designsystem.Spacing
import com.dardan.sleepguard.core.domain.recording.InterrupterStatus

/**
 * The Snore Interrupter on the bedside clock (SleepGuard's banner and overlay): while it may play,
 * the note and Mute for the night; while it plays, its name, Mute and Stop. Nothing once muted.
 */
@Composable
internal fun MelodyControls(status: InterrupterStatus, actions: BedsideActions) {
    val playing = status.playing
    Column(Modifier.padding(horizontal = Spacing.xl, vertical = Spacing.s)) {
        when {
            playing != null -> PlayingCard(melodyName(playing.id), actions)
            !status.muted -> EnabledBanner(actions.onMuteMelody)
        }
    }
}

@Composable
private fun EnabledBanner(onMute: () -> Unit) {
    val palette = SleepGuardTheme.palette
    Row(
        Modifier.fillMaxWidth().background(palette.bgCard, Radii.small).padding(start = Spacing.m),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        DecorativeIcon(R.drawable.ic_interrupter_note, palette.accent, size = 14.dp)
        Text(
            stringResource(R.string.interrupter_bedside_enabled),
            color = palette.textSecondary,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.weight(1f)
        )
        TextButton(onClick = onMute) {
            Text(
                stringResource(R.string.interrupter_mute),
                color = palette.accent,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun PlayingCard(name: Int, actions: BedsideActions) {
    val palette = SleepGuardTheme.palette
    Column(
        Modifier.fillMaxWidth()
            .background(palette.bgCard, Radii.card)
            .border(1.dp, palette.accent.copy(alpha = 0.4f), Radii.card)
            .padding(horizontal = Spacing.m, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            DecorativeIcon(R.drawable.ic_interrupter_note, palette.accent, size = 16.dp)
            Text(
                stringResource(R.string.interrupter_playing, stringResource(name)),
                color = palette.textPrimary,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            CardButton(stringResource(R.string.interrupter_mute), palette.textSecondary, actions.onMuteMelody)
            CardButton(stringResource(R.string.interrupter_stop), palette.accent, actions.onStopMelody)
        }
    }
}

@Composable
private fun RowScope.CardButton(title: String, color: Color, onClick: () -> Unit) {
    OutlinedButton(
        onClick = onClick,
        shape = Radii.small,
        modifier = Modifier.weight(1f).heightIn(min = 48.dp),
        border = BorderStroke(1.dp, color)
    ) {
        Text(title, color = color, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
    }
}
