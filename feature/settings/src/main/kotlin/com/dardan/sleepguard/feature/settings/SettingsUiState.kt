package com.dardan.sleepguard.feature.settings

import com.dardan.sleepguard.core.domain.settings.SleepPreferences

/**
 * What Settings shows: the stored settings once read, what the system allows the app
 * (`null` until the screen has checked), and the alert that is due, if any. The Health
 * switches show when the app [hasHealth]; [askingHealth] is the one waiting for Health
 * Connect's answer (the route shows Health Connect's screen while it is set).
 */
public data class SettingsUiState(
    val content: Content,
    val access: SettingsAccess? = null,
    val alert: SettingsAlert? = null,
    val hasHealth: Boolean = false,
    val askingHealth: HealthSetting? = null,
    /** The morning briefing's switch shows (remote config). */
    val hasBriefing: Boolean = true
) {
    public sealed interface Content {
        public data object Loading : Content

        public data class Loaded(val preferences: SleepPreferences) : Content
    }
}

/** What the system allows the app; either can change in the system's settings. */
public data class SettingsAccess(
    val microphone: Boolean,
    /** The system won't stop the app in the background to save battery. */
    val batteryUnrestricted: Boolean
)

/** The two Health switches (iOS's "Sync to Apple Health" and "Enhanced Sleep Tracking"). */
public enum class HealthSetting {
    /** Write each saved night to Health Connect. */
    SYNC,

    /** Read a wearable's sleep stages into the night. */
    ENHANCED_TRACKING
}

/** An alert the screen shows until it is answered or dismissed. */
public sealed interface SettingsAlert {
    /** Delete every night and its audio? */
    public data object ConfirmDeleteAll : SettingsAlert

    public data object DeleteAllFailed : SettingsAlert

    /**
     * A stricter limit deletes old audio at once, so it asks first: a lower value (as on iOS),
     * or [turningOn] the limit with this value.
     */
    public data class ConfirmStorageLimit(val megabytes: Int, val turningOn: Boolean = false) : SettingsAlert

    public data class ConfirmDayLimit(val days: Int, val turningOn: Boolean = false) : SettingsAlert

    /** A setting couldn't be stored; the previous value stays. */
    public data object SaveFailed : SettingsAlert

    /** A Health switch was turned on on a phone without Health Connect (or with an outdated one). */
    public data object HealthUnavailable : SettingsAlert
}
