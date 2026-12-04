package com.dardan.sleepguard.feature.onboarding

import com.dardan.sleepguard.core.domain.onboarding.OnboardingPage

/**
 * The onboarding: the pages this app shows, the one showing, whether Skip and Back are
 * offered, where each permission page's request stands, and how it was finished (the app
 * reacts by leaving onboarding).
 */
public data class OnboardingUiState(
    val pages: List<OnboardingPage>,
    val page: OnboardingPage,
    val showsSkip: Boolean,
    val showsBack: Boolean,
    val permissions: Map<OnboardingPage, OnboardingPermission> = emptyMap(),
    val finished: OnboardingFinish? = null
) {
    /** Where [page]'s request stands: not asked unless the screen said otherwise. */
    public fun permission(page: OnboardingPage): OnboardingPermission =
        permissions[page] ?: OnboardingPermission.NOT_ASKED
}

/** Where a permission a page asks for stands (SleepGuardContentKit's `OnboardingPermission`). */
public enum class OnboardingPermission {
    NOT_ASKED,

    /** The system's prompt is up: the route launches it while this is set. */
    REQUESTING,
    GRANTED
}

/** The last page's two ways out. */
public enum class OnboardingFinish {
    /** Onboarding ends and the prestart opens. */
    START_RECORDING,

    /** Onboarding ends on the dashboard. */
    BROWSE
}
