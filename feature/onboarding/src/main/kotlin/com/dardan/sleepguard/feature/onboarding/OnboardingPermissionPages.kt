package com.dardan.sleepguard.feature.onboarding

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.dardan.sleepguard.core.designsystem.SleepGuardTheme

/** The microphone: needed to hear snoring. Asks, or says it's ready; "not now" moves on. */
@Composable
internal fun MicrophonePage(permission: OnboardingPermission, onRequest: () -> Unit, onSkip: () -> Unit) {
    val palette = SleepGuardTheme.palette
    val granted = permission == OnboardingPermission.GRANTED
    OnboardingPageFrame(
        visual = {
            Ripple()
            Box(Modifier.size(120.dp).background(palette.accent.copy(alpha = 0.15f), CircleShape))
            Icon(
                painterResource(if (granted) R.drawable.ic_onboarding_granted else R.drawable.ic_onboarding_mic),
                null,
                Modifier.size(72.dp),
                tint = palette.accent
            )
        },
        text = {
            OnboardingTitle(stringResource(R.string.onboarding_microphone_title))
            OnboardingBody(stringResource(R.string.onboarding_microphone_body))
        },
        buttons = {
            OnboardingPrimaryButton(
                title = stringResource(
                    if (granted) R.string.onboarding_microphone_granted else R.string.onboarding_microphone_button
                ),
                onClick = onRequest,
                color = if (granted) palette.scoreGreen else palette.accent,
                busy = permission == OnboardingPermission.REQUESTING
            )
            OnboardingSecondaryButton(stringResource(R.string.onboarding_microphone_skip), onSkip)
        }
    )
}

/** Two rings spreading out from the icon, over and over. */
@Composable
private fun Ripple() {
    val accent = SleepGuardTheme.palette.accent
    val progress by rememberInfiniteTransition(label = "ripple").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(RIPPLE_MILLIS), RepeatMode.Restart),
        label = "ripple"
    )
    val scale = 1f + RIPPLE_GROWTH * progress
    Box(Modifier.size(180.dp).scale(scale).alpha(1f - progress).border(1.dp, accent.copy(alpha = 0.6f), CircleShape))
    Box(Modifier.size(220.dp).scale(scale).alpha(1f - progress).border(1.dp, accent.copy(alpha = 0.3f), CircleShape))
}

private const val RIPPLE_MILLIS = 1500
private const val RIPPLE_GROWTH = 0.4f
