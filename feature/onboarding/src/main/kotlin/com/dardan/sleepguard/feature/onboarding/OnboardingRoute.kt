package com.dardan.sleepguard.feature.onboarding

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dardan.sleepguard.core.domain.onboarding.OnboardingPage

/**
 * The onboarding, connected to its ViewModel and the system's permission prompt. The microphone
 * is checked each time the screen resumes (the user may have allowed it in the system's
 * settings). [onFinished] goes out to the app, which leaves onboarding.
 */
@Composable
public fun OnboardingRoute(viewModel: OnboardingViewModel, onFinished: (OnboardingFinish) -> Unit) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    LifecycleResumeEffect(context) {
        viewModel.onPermissionChecked(
            OnboardingPage.MICROPHONE,
            context.checkSelfPermission(Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
        )
        onPauseOrDispose {}
    }
    val microphone = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        viewModel.onPermissionResult(it)
    }
    val asking = state.permission(OnboardingPage.MICROPHONE) == OnboardingPermission.REQUESTING
    LaunchedEffect(asking) {
        if (asking) microphone.launch(Manifest.permission.RECORD_AUDIO)
    }
    LaunchedEffect(state.finished) {
        state.finished?.let(onFinished)
    }
    OnboardingScreen(
        state = state,
        actions = OnboardingActions(
            onNext = viewModel::onNext,
            onSkip = viewModel::onSkip,
            onBack = viewModel::onBack,
            onPageShown = viewModel::onPageShown,
            onRequestPermission = viewModel::onRequestPermission,
            onFinish = viewModel::onFinish
        )
    )
}
