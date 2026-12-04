package com.dardan.sleepguard.platform

import android.Manifest
import android.os.Build
import com.dardan.sleepguard.core.domain.onboarding.OnboardingPage

/**
 * The runtime permissions a night uses on this Android version: the one place that knows
 * which Android versions ask for which (features take the names as values).
 */
object NightPermissions {
    /** The notification the recording service shows; a permission only from Android 13. */
    val notification: String? =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) Manifest.permission.POST_NOTIFICATIONS else null

    /** What the prestart asks for: the microphone, and the notification where it's a permission. */
    val night: List<String> = listOfNotNull(Manifest.permission.RECORD_AUDIO, notification)

    /** What onboarding's permission pages ask for; no Notifications page where it isn't a permission. */
    val onboarding: Map<OnboardingPage, String> = buildMap {
        put(OnboardingPage.MICROPHONE, Manifest.permission.RECORD_AUDIO)
        notification?.let { put(OnboardingPage.NOTIFICATIONS, it) }
    }
}
