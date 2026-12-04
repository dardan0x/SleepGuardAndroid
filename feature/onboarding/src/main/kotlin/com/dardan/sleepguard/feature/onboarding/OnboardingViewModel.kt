package com.dardan.sleepguard.feature.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dardan.sleepguard.core.domain.common.suspendRunCatching
import com.dardan.sleepguard.core.domain.onboarding.OnboardingPage
import com.dardan.sleepguard.core.domain.onboarding.OnboardingPages
import com.dardan.sleepguard.core.domain.port.PreferencesStore
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * The first-launch onboarding, as on iOS: pages moved with Next, Skip (to the last page),
 * Back or a swipe; a permission page asks the system, shows "granted" for a moment and moves
 * on, or moves on at once when refused (the app works without it). The last page's buttons
 * finish onboarding: it is stored as done, and the state says how, for the app to act on.
 */
public class OnboardingViewModel(
    private val pages: OnboardingPages,
    // A plain write: the port itself.
    private val preferences: PreferencesStore
) : ViewModel() {
    private val state = MutableStateFlow(at(pages.first, emptyMap()))
    public val uiState: StateFlow<OnboardingUiState> = state.asStateFlow()

    public fun onNext(): Unit = moveTo(pages.next(after = state.value.page))

    public fun onSkip(): Unit = moveTo(pages.last)

    public fun onBack(): Unit = moveTo(pages.previous(before = state.value.page))

    /** The user swiped to [page]. */
    public fun onPageShown(page: OnboardingPage): Unit = moveTo(page)

    /**
     * The screen checked [page]'s permission (when it shows, and on each return to the app,
     * where it may have changed in the system's settings). No auto-advance; a request under
     * way is left to its answer.
     */
    public fun onPermissionChecked(page: OnboardingPage, granted: Boolean) {
        val now = state.value.permission(page)
        when {
            granted -> setPermission(page, OnboardingPermission.GRANTED)
            now == OnboardingPermission.GRANTED -> setPermission(page, OnboardingPermission.NOT_ASKED)
        }
    }

    /** The current page's main button: ask, or go on when already granted. */
    public fun onRequestPermission() {
        val page = state.value.page
        when (state.value.permission(page)) {
            OnboardingPermission.GRANTED -> onNext()
            OnboardingPermission.NOT_ASKED -> setPermission(page, OnboardingPermission.REQUESTING)
            OnboardingPermission.REQUESTING -> Unit
        }
    }

    /** The system answered the current page's request. */
    public fun onPermissionResult(granted: Boolean) {
        val page = state.value.page
        if (!granted) {
            setPermission(page, OnboardingPermission.NOT_ASKED)
            onNext()
            return
        }
        setPermission(page, OnboardingPermission.GRANTED)
        viewModelScope.launch {
            delay(GRANTED_PAUSE)
            // Only if the user is still there: they may have moved on meanwhile.
            if (state.value.page == page) onNext()
        }
    }

    /** One of the last page's buttons: onboarding is done. */
    public fun onFinish(how: OnboardingFinish) {
        state.update { it.copy(finished = how) }
        viewModelScope.launch {
            // Not stored if the write fails: onboarding shows again at the next launch, nothing is lost.
            suspendRunCatching { preferences.update { it.copy(hasCompletedOnboarding = true) } }
        }
    }

    private fun moveTo(page: OnboardingPage) {
        state.update { at(page, it.permissions) }
    }

    private fun setPermission(page: OnboardingPage, permission: OnboardingPermission) {
        state.update { it.copy(permissions = it.permissions + (page to permission)) }
    }

    private fun at(page: OnboardingPage, permissions: Map<OnboardingPage, OnboardingPermission>) = OnboardingUiState(
        pages = pages.pages,
        page = page,
        showsSkip = pages.showsSkip(on = page),
        showsBack = pages.showsBack(on = page),
        permissions = permissions
    )

    private companion object {
        /** How long "granted" shows before the next page (SleepGuard's 0.8 s). */
        val GRANTED_PAUSE = 800.milliseconds
    }
}
