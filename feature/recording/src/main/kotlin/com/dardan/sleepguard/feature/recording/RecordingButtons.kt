package com.dardan.sleepguard.feature.recording

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dardan.sleepguard.core.designsystem.Radii
import com.dardan.sleepguard.core.designsystem.SleepGuardTheme

/** The large glowing card button behind Start and Stop: the brand's recording red around a card face. */
@Composable
private fun RecordingActionButton(
    height: Dp,
    enabled: Boolean,
    onClick: () -> Unit,
    content: @Composable RowScope.() -> Unit
) {
    val palette = SleepGuardTheme.palette
    val red = palette.destructive
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(height)
            .dropShadow(Radii.card, Shadow(radius = 16.dp, color = red.copy(alpha = GLOW_ALPHA)))
            .clip(Radii.card)
            .background(palette.bgCard)
            .border(1.dp, Brush.horizontalGradient(listOf(red.copy(alpha = 0.6f), red.copy(alpha = 0.1f))), Radii.card)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick),
        horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
        content = content
    )
}

@Composable
internal fun StartRecordingButton(onClick: () -> Unit) {
    val palette = SleepGuardTheme.palette
    val pulse by rememberInfiniteTransition(label = "pulse").animateFloat(
        initialValue = 1f,
        targetValue = PULSE_SCALE,
        animationSpec = infiniteRepeatable(tween(PULSE_MILLIS), RepeatMode.Reverse),
        label = "pulse"
    )
    RecordingActionButton(height = 56.dp, enabled = true, onClick = onClick) {
        Box(contentAlignment = Alignment.Center) {
            Box(Modifier.size(20.dp).scale(pulse).background(palette.destructive.copy(alpha = 0.25f), CircleShape))
            Box(Modifier.size(10.dp).background(palette.destructive, CircleShape))
        }
        Text(
            stringResource(R.string.recording_action_start),
            color = palette.textPrimary,
            fontSize = 17.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
internal fun StopRecordingButton(enabled: Boolean, onClick: () -> Unit) {
    val palette = SleepGuardTheme.palette
    RecordingActionButton(height = 52.dp, enabled = enabled, onClick = onClick) {
        Box(Modifier.size(12.dp).background(palette.destructive, RoundedCornerShape(3.dp)))
        Text(
            stringResource(R.string.recording_action_stop),
            color = palette.textPrimary.copy(alpha = if (enabled) 1f else DISABLED_ALPHA),
            fontSize = 17.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

private const val GLOW_ALPHA = 0.35f
private const val PULSE_SCALE = 1.4f
private const val PULSE_MILLIS = 1200
private const val DISABLED_ALPHA = 0.4f
