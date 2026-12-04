package com.dardan.sleepguard.feature.settings

import com.dardan.sleepguard.core.domain.settings.SleepPreferences

/**
 * What Settings shows: the stored settings once read, what the system allows the app
 * (`null` until the screen has checked), and the alert that is due, if any.
 */
public data class SettingsUiState(
    val content: Content,
    val access: SettingsAccess? = null,
    val alert: SettingsAlert? = null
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
}
