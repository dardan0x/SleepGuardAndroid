package com.dardan.sleepguard.feature.update

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dardan.sleepguard.core.designsystem.Radii
import com.dardan.sleepguard.core.designsystem.SleepGuardPalette
import com.dardan.sleepguard.core.designsystem.SleepGuardTheme
import com.dardan.sleepguard.core.designsystem.Spacing

/**
 * iOS's `UpdateGateView`: over a dimmed app, a card with the update's title and reason, Update
 * Now, and Not Now unless the update is [required]. Taps outside the card do nothing.
 */
@Composable
internal fun UpdateGateScreen(required: Boolean, appName: String, onUpdate: () -> Unit, onLater: () -> Unit) {
    val palette = SleepGuardTheme.palette
    Box(
        Modifier
            .fillMaxSize()
            .background(palette.bgPrimary.copy(alpha = SCRIM_ALPHA))
            // The app beneath takes no taps while the gate shows.
            .clickable(remember { MutableInteractionSource() }, indication = null, onClick = {})
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState()),
        contentAlignment = Alignment.Center
    ) {
        Column(
            Modifier
                .padding(horizontal = 32.dp, vertical = Spacing.xl)
                .background(palette.bgCard, Radii.card)
                .padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(Spacing.m)
        ) {
            Icon(
                painterResource(R.drawable.ic_update_arrow),
                contentDescription = null,
                tint = palette.accent,
                modifier = Modifier.size(48.dp)
            )
            Text(
                stringResource(if (required) R.string.update_hard_title else R.string.update_soft_title),
                color = palette.textPrimary,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier.semantics { heading() }
            )
            Text(
                stringResource(if (required) R.string.update_hard_body else R.string.update_soft_body, appName),
                color = palette.textSecondary,
                fontSize = 15.sp,
                textAlign = TextAlign.Center
            )
            Button(
                onClick = onUpdate,
                shape = Radii.small,
                colors = ButtonDefaults.buttonColors(
                    containerColor = palette.accent,
                    contentColor = palette.textPrimary
                ),
                modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp)
            ) {
                Text(stringResource(R.string.update_action_update), fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
            }
            if (!required) {
                TextButton(onClick = onLater, modifier = Modifier.heightIn(min = 48.dp)) {
                    Text(
                        stringResource(R.string.update_action_later),
                        color = palette.textTertiary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}

/** iOS's dimming of the app beneath. */
private const val SCRIM_ALPHA = 0.92f

@Preview
@Composable
private fun RequiredPreview() = SleepGuardTheme(SleepGuardPalette) { UpdateGateScreen(true, "SleepGuard", {}, {}) }

@Preview
@Composable
private fun RecommendedPreview() = SleepGuardTheme(SleepGuardPalette) {
    UpdateGateScreen(false, "SleepGuard", {}, {})
}
