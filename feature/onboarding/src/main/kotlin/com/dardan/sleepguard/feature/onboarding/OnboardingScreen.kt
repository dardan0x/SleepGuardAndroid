package com.dardan.sleepguard.feature.onboarding

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dardan.sleepguard.core.designsystem.SleepGuardTheme
import com.dardan.sleepguard.core.domain.onboarding.OnboardingPage

/** What the onboarding's taps and swipes do. */
internal class OnboardingActions(
    val onNext: () -> Unit,
    val onSkip: () -> Unit,
    val onBack: () -> Unit,
    val onPageShown: (OnboardingPage) -> Unit,
    val onRequestPermission: () -> Unit,
    val onOpenBatterySettings: () -> Unit,
    val onFinish: (OnboardingFinish) -> Unit
)

/** The pages, swiped or moved with the buttons; Skip at the top, the dots and Back at the bottom. */
@Composable
internal fun OnboardingScreen(state: OnboardingUiState, appName: String, actions: OnboardingActions) {
    val pager = rememberPagerState(state.pages.indexOf(state.page)) { state.pages.size }
    val target = state.pages.indexOf(state.page)
    LaunchedEffect(target) {
        if (pager.currentPage != target) pager.animateScrollToPage(target)
    }
    val current by rememberUpdatedState(state)
    LaunchedEffect(pager) {
        snapshotFlow { pager.settledPage }.collect { actions.onPageShown(current.pages[it]) }
    }
    Column(Modifier.fillMaxSize()) {
        Box(Modifier.fillMaxWidth().height(48.dp), contentAlignment = Alignment.CenterEnd) {
            if (state.showsSkip) QuietButton(stringResource(R.string.onboarding_skip), actions.onSkip)
        }
        HorizontalPager(pager, Modifier.weight(1f)) { index ->
            Page(state.pages[index], state, appName, actions)
        }
        Column(
            Modifier.fillMaxWidth().padding(bottom = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OnboardingDots(state.pages, state.page)
            Box(Modifier.alpha(if (state.showsBack) 1f else 0f)) {
                QuietButton(stringResource(R.string.onboarding_back), actions.onBack, enabled = state.showsBack)
            }
        }
    }
}

@Composable
private fun Page(page: OnboardingPage, state: OnboardingUiState, appName: String, actions: OnboardingActions) {
    when (page) {
        OnboardingPage.WELCOME -> WelcomePage(actions.onNext)

        OnboardingPage.FEATURES -> FeaturesPage(actions.onNext)

        OnboardingPage.PRIVACY -> PrivacyPage(actions.onNext)

        OnboardingPage.MICROPHONE -> MicrophonePage(state.permission(page), actions.onRequestPermission, actions.onNext)

        OnboardingPage.NOTIFICATIONS ->
            NotificationsPage(state.permission(page), actions.onRequestPermission, actions.onNext)

        OnboardingPage.BATTERY -> BatteryPage(
            appName,
            unrestricted = state.permission(page) == OnboardingPermission.GRANTED,
            onOpenSettings = actions.onOpenBatterySettings,
            onNext = actions.onNext
        )

        OnboardingPage.HEALTH -> HealthPage(state.permission(page), actions.onRequestPermission, actions.onNext)

        OnboardingPage.START -> StartPage(actions.onFinish)
    }
}

@Composable
private fun QuietButton(text: String, onClick: () -> Unit, enabled: Boolean = true) {
    TextButton(onClick = onClick, enabled = enabled, modifier = Modifier.padding(horizontal = 8.dp)) {
        Text(text, color = SleepGuardTheme.palette.textSecondary, fontSize = 15.sp, fontWeight = FontWeight.Medium)
    }
}
