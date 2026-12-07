package com.dardan.sleepguard.adapter.persistence.datastore

import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import com.dardan.sleepguard.core.domain.detection.DetectionSensitivity
import com.dardan.sleepguard.core.domain.interrupter.SnoreInterrupterMode
import com.dardan.sleepguard.core.domain.recording.RecordingDelay
import com.dardan.sleepguard.core.domain.settings.SleepPreferences
import java.time.Instant

/**
 * [SleepPreferences] in DataStore: the keys and stored values are SleepSettings'
 * `PreferencesDefaults` (iOS; `enhancedSleepTracking` is SleepGuard's `UserPreferences`),
 * and so is what reads as a default: a missing key, an unknown sensitivity, a limit that
 * isn't positive, a delay that isn't one of the options, a mode that isn't one, a melody id that
 * isn't positive.
 */
internal object PreferencesCodec {
    val SENSITIVITY = stringPreferencesKey("detectionSensitivity")
    val DETECT_SLEEP_TALKING = booleanPreferencesKey("detectSleepTalking")
    val LIMIT_STORAGE = booleanPreferencesKey("limitStorageEnabled")
    val STORAGE_LIMIT_MB = intPreferencesKey("storageLimitMB")
    val LIMIT_DAYS = booleanPreferencesKey("limitDaysEnabled")
    val MAX_DAYS = intPreferencesKey("maxDays")
    val RECORDING_DELAY = intPreferencesKey("recordingDelayMinutes")
    val HAS_COMPLETED_ONBOARDING = booleanPreferencesKey("hasCompletedOnboarding")
    val SYNC_TO_HEALTH = booleanPreferencesKey("syncToHealthKit")
    val ENHANCED_SLEEP_TRACKING = booleanPreferencesKey("enhancedSleepTracking")
    val INTERRUPTER_MODE = stringPreferencesKey("snoreInterrupterMode")
    val MELODY_ID = intPreferencesKey("snoreInterrupterMelodyID")
    val HAS_COMPLETED_PROFILE = booleanPreferencesKey("hasCompletedProfile")
    val PROFILE_PROMPT_DISMISS_COUNT = intPreferencesKey("profilePromptDismissCount")
    val BRIEFING_ENABLED = booleanPreferencesKey("briefingEnabled")

    /** iOS keeps a `Date`; here, milliseconds since 1970 under the same key. */
    val LAST_BRIEFING_SHOWN = longPreferencesKey("lastBriefingShownDate")

    /** iOS's `UpdateGateView` keeps it in `@AppStorage`, under this key. */
    val LAST_SOFT_UPDATE_PROMPT_VERSION = stringPreferencesKey("lastSoftUpdatePromptVersion")

    private val fallback = SleepPreferences()

    fun read(stored: Preferences): SleepPreferences = SleepPreferences(
        sensitivity = DetectionSensitivity.entries.firstOrNull { it.stored == stored[SENSITIVITY] }
            ?: fallback.sensitivity,
        detectSleepTalking = stored[DETECT_SLEEP_TALKING] ?: fallback.detectSleepTalking,
        limitStorage = stored[LIMIT_STORAGE] ?: fallback.limitStorage,
        storageLimitMegabytes = positive(stored[STORAGE_LIMIT_MB], fallback.storageLimitMegabytes),
        limitDays = stored[LIMIT_DAYS] ?: fallback.limitDays,
        maxDays = positive(stored[MAX_DAYS], fallback.maxDays),
        recordingDelayMinutes = RecordingDelay.valid(stored[RECORDING_DELAY] ?: fallback.recordingDelayMinutes),
        hasCompletedOnboarding = stored[HAS_COMPLETED_ONBOARDING] ?: fallback.hasCompletedOnboarding,
        syncToHealth = stored[SYNC_TO_HEALTH] ?: fallback.syncToHealth,
        enhancedSleepTracking = stored[ENHANCED_SLEEP_TRACKING] ?: fallback.enhancedSleepTracking,
        interrupterMode = SnoreInterrupterMode.fromStored(stored[INTERRUPTER_MODE]),
        melodyId = positive(stored[MELODY_ID], fallback.melodyId),
        hasCompletedProfile = stored[HAS_COMPLETED_PROFILE] ?: fallback.hasCompletedProfile,
        profilePromptDismissCount = stored[PROFILE_PROMPT_DISMISS_COUNT] ?: fallback.profilePromptDismissCount,
        briefingEnabled = stored[BRIEFING_ENABLED] ?: fallback.briefingEnabled,
        lastBriefingShown = stored[LAST_BRIEFING_SHOWN]?.let(Instant::ofEpochMilli),
        lastSoftUpdatePromptVersion = stored[LAST_SOFT_UPDATE_PROMPT_VERSION]
    )

    fun write(preferences: SleepPreferences, into: MutablePreferences) {
        into[SENSITIVITY] = preferences.sensitivity.stored
        into[DETECT_SLEEP_TALKING] = preferences.detectSleepTalking
        into[LIMIT_STORAGE] = preferences.limitStorage
        into[STORAGE_LIMIT_MB] = preferences.storageLimitMegabytes
        into[LIMIT_DAYS] = preferences.limitDays
        into[MAX_DAYS] = preferences.maxDays
        into[RECORDING_DELAY] = preferences.recordingDelayMinutes
        into[HAS_COMPLETED_ONBOARDING] = preferences.hasCompletedOnboarding
        into[SYNC_TO_HEALTH] = preferences.syncToHealth
        into[ENHANCED_SLEEP_TRACKING] = preferences.enhancedSleepTracking
        into[INTERRUPTER_MODE] = preferences.interrupterMode.stored
        into[MELODY_ID] = preferences.melodyId
        into[HAS_COMPLETED_PROFILE] = preferences.hasCompletedProfile
        into[PROFILE_PROMPT_DISMISS_COUNT] = preferences.profilePromptDismissCount
        into[BRIEFING_ENABLED] = preferences.briefingEnabled
        val shown = preferences.lastBriefingShown
        if (shown == null) into.remove(LAST_BRIEFING_SHOWN) else into[LAST_BRIEFING_SHOWN] = shown.toEpochMilli()
        val putOff = preferences.lastSoftUpdatePromptVersion
        if (putOff == null) {
            into.remove(LAST_SOFT_UPDATE_PROMPT_VERSION)
        } else {
            into[LAST_SOFT_UPDATE_PROMPT_VERSION] = putOff
        }
    }

    /** A stored number that isn't positive reads as the default, as on iOS. */
    private fun positive(stored: Int?, default: Int): Int = stored?.takeIf { it > 0 } ?: default

    /** SleepCore's raw values. */
    private val DetectionSensitivity.stored: String
        get() = name.lowercase()
}
