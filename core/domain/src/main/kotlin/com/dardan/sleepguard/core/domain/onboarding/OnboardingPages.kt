package com.dardan.sleepguard.core.domain.onboarding

/** A page of the first-launch onboarding (SleepCore's `OnboardingPage`, plus Android's two). */
public enum class OnboardingPage {
    WELCOME,
    FEATURES,
    PRIVACY,

    /** Asks for sleep data; only in an app that has it. */
    HEALTH,

    /** Asks for the microphone. */
    MICROPHONE,

    /** Android: asks for the notification that keeps a night recording; only where it's a permission. */
    NOTIFICATIONS,

    /** Android: how to keep the system from stopping a night; only in an app that offers it. */
    BATTERY,

    /** Start a night, or just look around. */
    START
}

/**
 * Which onboarding pages an app shows, in order, and how one moves between them: Next goes
 * one page on, Skip goes to the last page, Back is offered between the first and the last.
 * SleepCore's `OnboardingPages`; the Android pages are off unless the app asks for them, so
 * SleepCore's cases hold unchanged.
 */
public class OnboardingPages(hasHealth: Boolean, hasNotifications: Boolean = false, hasBattery: Boolean = false) {
    public val pages: List<OnboardingPage> = OnboardingPage.entries.filter {
        when (it) {
            OnboardingPage.HEALTH -> hasHealth
            OnboardingPage.NOTIFICATIONS -> hasNotifications
            OnboardingPage.BATTERY -> hasBattery
            else -> true
        }
    }

    public val first: OnboardingPage get() = pages.first()

    /** Skip lands here: the page that finishes onboarding. */
    public val last: OnboardingPage get() = pages.last()

    /** The page after [page]; the last page stays where it is (and so does a page this app doesn't show). */
    public fun next(after: OnboardingPage): OnboardingPage {
        val index = pages.indexOf(after)
        return if (index == -1 || index + 1 >= pages.size) last else pages[index + 1]
    }

    /** The page before [page]; the first stays where it is. */
    public fun previous(before: OnboardingPage): OnboardingPage {
        val index = pages.indexOf(before)
        return if (index <= 0) first else pages[index - 1]
    }

    /** Skip shows until the last page. */
    public fun showsSkip(on: OnboardingPage): Boolean = on != last

    /** Back shows after the first page and before the last. */
    public fun showsBack(on: OnboardingPage): Boolean = on != first && on != last
}
