package com.dardan.sleepguard.feature.onboarding

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.dardan.sleepguard.core.designsystem.SleepGuardPalette
import com.dardan.sleepguard.core.designsystem.SleepGuardTheme
import com.dardan.sleepguard.core.domain.onboarding.OnboardingPage
import com.dardan.sleepguard.core.domain.onboarding.OnboardingPages

private val noActions = OnboardingActions({}, {}, {}, {}, {}, {}, {})

private fun stateOn(
    page: OnboardingPage,
    permission: OnboardingPermission = OnboardingPermission.NOT_ASKED
): OnboardingUiState {
    val pages = OnboardingPages(hasHealth = true, hasNotifications = true, hasBattery = true)
    return OnboardingUiState(
        pages.pages,
        page,
        pages.showsSkip(on = page),
        pages.showsBack(on = page),
        mapOf(page to permission)
    )
}

@Composable
private fun PreviewFrame(state: OnboardingUiState) {
    SleepGuardTheme(SleepGuardPalette) {
        Box(Modifier.background(SleepGuardTheme.palette.bgPrimary)) { OnboardingScreen(state, "SleepGuard", noActions) }
    }
}

@Preview(heightDp = 800)
@Composable
private fun WelcomePreview() = PreviewFrame(stateOn(OnboardingPage.WELCOME))

@Preview(heightDp = 800)
@Composable
private fun FeaturesPreview() = PreviewFrame(stateOn(OnboardingPage.FEATURES))

@Preview(heightDp = 800)
@Composable
private fun PrivacyPreview() = PreviewFrame(stateOn(OnboardingPage.PRIVACY))

@Preview(heightDp = 800)
@Composable
private fun HealthPreview() = PreviewFrame(stateOn(OnboardingPage.HEALTH))

@Preview(heightDp = 800)
@Composable
private fun MicrophonePreview() = PreviewFrame(stateOn(OnboardingPage.MICROPHONE))

@Preview(heightDp = 800)
@Composable
private fun MicrophoneGrantedPreview() = PreviewFrame(stateOn(OnboardingPage.MICROPHONE, OnboardingPermission.GRANTED))

@Preview(heightDp = 800)
@Composable
private fun StartPreview() = PreviewFrame(stateOn(OnboardingPage.START))

@Preview(heightDp = 800)
@Composable
private fun NotificationsPreview() = PreviewFrame(stateOn(OnboardingPage.NOTIFICATIONS))

@Preview(heightDp = 800)
@Composable
private fun BatteryPreview() = PreviewFrame(stateOn(OnboardingPage.BATTERY))
