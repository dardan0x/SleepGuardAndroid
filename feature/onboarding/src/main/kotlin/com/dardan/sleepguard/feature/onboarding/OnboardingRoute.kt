package com.dardan.sleepguard.feature.onboarding

import android.content.pm.PackageManager
import android.os.PowerManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContract
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dardan.sleepguard.core.domain.onboarding.OnboardingPage

/**
 * The onboarding, connected to its ViewModel and the system. [permissions] are the system
 * permissions the app's permission pages ask for (the app knows which this Android version
 * has); [healthAccess] is the health store's own screen asking for access (`null` in an app
 * without one). Each, and background battery use, is checked every time the screen resumes
 * (the user may have changed them in the system's settings). [onOpenBatterySettings] and
 * [onFinished] go out to the app; [onFinished] leaves onboarding.
 */
@Composable
public fun OnboardingRoute(
    viewModel: OnboardingViewModel,
    appName: String,
    permissions: Map<OnboardingPage, String>,
    healthAccess: ActivityResultContract<Unit, Boolean>?,
    onOpenBatterySettings: () -> Unit,
    onFinished: (OnboardingFinish) -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    LifecycleResumeEffect(context) {
        permissions.forEach { (page, permission) ->
            viewModel.onPermissionChecked(
                page,
                context.checkSelfPermission(permission) == PackageManager.PERMISSION_GRANTED
            )
        }
        val power = context.getSystemService(PowerManager::class.java)
        viewModel.onPermissionChecked(
            OnboardingPage.BATTERY,
            power.isIgnoringBatteryOptimizations(context.packageName)
        )
        viewModel.onCheckHealth()
        onPauseOrDispose {}
    }
    val request = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        viewModel.onPermissionResult(it)
    }
    // The permission the current page is asking for, while it asks.
    val asking = state.page.takeIf { state.permission(it) == OnboardingPermission.REQUESTING }?.let(permissions::get)
    LaunchedEffect(asking) {
        asking?.let(request::launch)
    }
    val requestHealth = healthAccess?.let { rememberLauncherForActivityResult(it, viewModel::onPermissionResult) }
    val askingHealth = state.page == OnboardingPage.HEALTH &&
        state.permission(OnboardingPage.HEALTH) == OnboardingPermission.REQUESTING
    LaunchedEffect(askingHealth) {
        if (askingHealth) requestHealth?.launch(Unit)
    }
    // The system's Back goes a page back; from the first page it leaves the app.
    BackHandler(enabled = state.page != state.pages.first(), onBack = viewModel::onBack)
    LaunchedEffect(state.finished) {
        state.finished?.let(onFinished)
    }
    OnboardingScreen(
        state = state,
        appName = appName,
        actions = OnboardingActions(
            onNext = viewModel::onNext,
            onSkip = viewModel::onSkip,
            onBack = viewModel::onBack,
            onPageShown = viewModel::onPageShown,
            onRequestPermission = viewModel::onRequestPermission,
            onOpenBatterySettings = onOpenBatterySettings,
            onFinish = viewModel::onFinish
        )
    )
}
