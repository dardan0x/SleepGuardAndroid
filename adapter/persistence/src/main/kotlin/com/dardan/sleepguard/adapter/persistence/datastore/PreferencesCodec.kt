package com.dardan.sleepguard.adapter.persistence.datastore

import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import com.dardan.sleepguard.core.domain.detection.DetectionSensitivity
import com.dardan.sleepguard.core.domain.recording.RecordingDelay
import com.dardan.sleepguard.core.domain.settings.SleepPreferences

/**
 * [SleepPreferences] in DataStore: the keys and stored values are SleepSettings'
 * `PreferencesDefaults` (iOS), and so is what reads as a default: a missing key, an unknown
 * sensitivity, a limit that isn't positive, a delay that isn't one of the options.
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
        hasCompletedOnboarding = stored[HAS_COMPLETED_ONBOARDING] ?: fallback.hasCompletedOnboarding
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
    }

    /** SleepCore's raw values. */
    private val DetectionSensitivity.stored: String
        get() = name.lowercase()
}
