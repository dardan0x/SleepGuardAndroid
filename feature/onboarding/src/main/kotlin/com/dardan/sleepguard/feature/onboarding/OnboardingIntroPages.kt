package com.dardan.sleepguard.feature.onboarding

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dardan.sleepguard.core.designsystem.Radii
import com.dardan.sleepguard.core.designsystem.SleepGuardTheme
import com.dardan.sleepguard.core.designsystem.StartRecordingButton

/** An emoji in a tinted circle: the welcome and start pages' picture. */
@Composable
private fun EmojiCircle(emoji: String, brush: Brush) {
    Box(Modifier.size(140.dp).background(brush, CircleShape), contentAlignment = Alignment.Center) {
        Text(emoji, fontSize = 60.sp)
    }
}

@Composable
internal fun WelcomePage(onNext: () -> Unit) {
    val palette = SleepGuardTheme.palette
    OnboardingPageFrame(
        visual = { EmojiCircle("😴", Brush.linearGradient(listOf(palette.accent, palette.accent.copy(alpha = 0.6f)))) },
        text = {
            OnboardingTitle(stringResource(R.string.onboarding_welcome_title))
            OnboardingBody(stringResource(R.string.onboarding_welcome_body))
            OnboardingBadge(
                stringResource(R.string.onboarding_welcome_badge),
                palette.accent,
                palette.accent.copy(alpha = 0.15f)
            )
        },
        buttons = { OnboardingPrimaryButton(stringResource(R.string.onboarding_welcome_button), onNext) }
    )
}

@Composable
internal fun FeaturesPage(onNext: () -> Unit) {
    OnboardingPageFrame(
        visual = {},
        text = {
            OnboardingTitle(stringResource(R.string.onboarding_features_title))
            FeatureCard(
                "😴",
                stringResource(R.string.onboarding_features_score_title),
                stringResource(R.string.onboarding_features_score_description)
            )
            FeatureCard(
                "🎤",
                stringResource(R.string.onboarding_features_detection_title),
                stringResource(R.string.onboarding_features_detection_description)
            )
            FeatureCard(
                "📊",
                stringResource(R.string.onboarding_features_trends_title),
                stringResource(R.string.onboarding_features_trends_description)
            )
        },
        buttons = { OnboardingPrimaryButton(stringResource(R.string.onboarding_features_button), onNext) }
    )
}

/** One thing the app does: an emoji, a title and a line. Read as one element. */
@Composable
private fun FeatureCard(emoji: String, title: String, description: String) {
    val palette = SleepGuardTheme.palette
    Row(
        Modifier
            .fillMaxWidth()
            .background(palette.bgCard, Radii.card)
            .padding(16.dp)
            .semantics(mergeDescendants = true) {},
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier.size(48.dp).background(palette.bgElevated, Radii.small).clearAndSetSemantics {},
            contentAlignment = Alignment.Center
        ) { Text(emoji, fontSize = 28.sp) }
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(title, color = palette.textPrimary, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            Text(description, color = palette.textSecondary, fontSize = 13.sp)
        }
    }
}

@Composable
internal fun PrivacyPage(onNext: () -> Unit) {
    val palette = SleepGuardTheme.palette
    OnboardingPageFrame(
        visual = {
            Box(Modifier.size(160.dp).background(palette.scoreGreen.copy(alpha = 0.15f), CircleShape))
            Icon(
                painterResource(R.drawable.ic_onboarding_shield),
                null,
                Modifier.size(72.dp),
                tint = palette.scoreGreen
            )
        },
        text = {
            OnboardingTitle(stringResource(R.string.onboarding_privacy_title))
            OnboardingBody(stringResource(R.string.onboarding_privacy_body))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(
                    painterResource(R.drawable.ic_onboarding_lock),
                    null,
                    Modifier.size(14.dp),
                    tint = palette.scoreGreen
                )
                Text(
                    stringResource(R.string.onboarding_privacy_badge),
                    color = palette.scoreGreen,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        },
        buttons = { OnboardingPrimaryButton(stringResource(R.string.onboarding_privacy_button), onNext) }
    )
}

/** The last page: start a night, or just look around. */
@Composable
internal fun StartPage(onFinish: (OnboardingFinish) -> Unit) {
    val palette = SleepGuardTheme.palette
    OnboardingPageFrame(
        visual = { EmojiCircle("🌙", SolidColor(palette.accent.copy(alpha = 0.15f))) },
        text = {
            OnboardingTitle(stringResource(R.string.onboarding_start_title))
            OnboardingBody(stringResource(R.string.onboarding_start_body))
            OnboardingBadge(stringResource(R.string.onboarding_start_badge), palette.textSecondary, palette.bgElevated)
        },
        buttons = {
            StartRecordingButton(stringResource(R.string.onboarding_start_button)) {
                onFinish(OnboardingFinish.START_RECORDING)
            }
            OnboardingSecondaryButton(stringResource(R.string.onboarding_start_browse)) {
                onFinish(OnboardingFinish.BROWSE)
            }
        }
    )
}
