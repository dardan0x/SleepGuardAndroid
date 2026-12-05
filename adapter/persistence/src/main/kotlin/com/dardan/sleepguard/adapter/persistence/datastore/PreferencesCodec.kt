package com.dardan.sleepguard.adapter.persistence.datastore

import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import com.dardan.sleepguard.core.domain.detection.DetectionSensitivity
import com.dardan.sleepguard.core.domain.interrupter.SnoreInterrupterMode
import com.dardan.sleepguard.core.domain.recording.RecordingDelay
import com.dardan.sleepguard.core.domain.settings.SleepPreferences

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

    private val fallback = SleepPreferences()

    fun read(stored: Preferences): SleepPreferences = SleepPreferences(
        sensitivity = DetectionSensitivity.entries.firstOrNull { it.stored == stored[SENSITIVITY] }
            ?: fallback.sensitivity,
        detectSleepTalking = stored[DETECT_SLEEP_TALKING] ?: fallback.detectSleepTalking,
        limitStorage = stored[LIMIT_STORAGE] ?: fallback.limitStorage,
        storageLimitMegabytes = stored[STORAGE_LIMIT_MB]?.takeIf { it > 0 } ?: fallback.storageLimitMegabytes,
        limitDays = stored[LIMIT_DAYS] ?: fallback.limitDays,
        maxDays = stored[MAX_DAYS]?.takeIf { it > 0 } ?: fallback.maxDays,
        recordingDelayMinutes = RecordingDelay.valid(stored[RECORDING_DELAY] ?: fallback.recordingDelayMinutes),
        hasCompletedOnboarding = stored[HAS_COMPLETED_ONBOARDING] ?: fallback.hasCompletedOnboarding,
        syncToHealth = stored[SYNC_TO_HEALTH] ?: fallback.syncToHealth,
        enhancedSleepTracking = stored[ENHANCED_SLEEP_TRACKING] ?: fallback.enhancedSleepTracking,
        interrupterMode = SnoreInterrupterMode.fromStored(stored[INTERRUPTER_MODE]),
        melodyId = stored[MELODY_ID]?.takeIf { it > 0 } ?: fallback.melodyId,
        hasCompletedProfile = stored[HAS_COMPLETED_PROFILE] ?: fallback.hasCompletedProfile,
        profilePromptDismissCount = stored[PROFILE_PROMPT_DISMISS_COUNT] ?: fallback.profilePromptDismissCount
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
    }

    /** SleepCore's raw values. */
    private val DetectionSensitivity.stored: String
        get() = name.lowercase()
}
