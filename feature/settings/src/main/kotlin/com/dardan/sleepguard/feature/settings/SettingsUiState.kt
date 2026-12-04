package com.dardan.sleepguard.feature.settings

import com.dardan.sleepguard.core.domain.settings.SleepPreferences

/**
 * What Settings shows: the stored settings once read, whether the microphone is allowed
 * (`null` until the screen has checked), and the alert that is due, if any.
 */
public data class SettingsUiState(
    val content: Content,
    val microphoneAllowed: Boolean? = null,
    val alert: SettingsAlert? = null
) {
    public sealed interface Content {
        public data object Loading : Content

        public data class Loaded(val preferences: SleepPreferences) : Content
    }
}

/** An alert the screen shows until it is answered or dismissed. */
public sealed interface SettingsAlert {
    /** Delete every night and its audio? */
    public data object ConfirmDeleteAll : SettingsAlert

    public data object DeleteAllFailed : SettingsAlert

    /** A lower limit deletes old audio at once, so it asks first, as on iOS. */
    public data class ConfirmLowerStorageLimit(val megabytes: Int) : SettingsAlert

    public data class ConfirmLowerDayLimit(val days: Int) : SettingsAlert

    /** A setting couldn't be stored; the previous value stays. */
    public data object SaveFailed : SettingsAlert
}
