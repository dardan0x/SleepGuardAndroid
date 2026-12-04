package com.dardan.sleepguard.core.domain.port

import com.dardan.sleepguard.core.domain.settings.SleepPreferences
import kotlinx.coroutines.flow.Flow

/** The user's settings, read and written as one value. */
public interface PreferencesStore {
    /**
     * The settings now and after every change. A setting never stored, or stored with a value
     * that is no longer valid, reads as its default; storage that can't be read reads as every
     * default, so this never fails for that reason.
     */
    public fun observe(): Flow<SleepPreferences>

    /**
     * Replaces the settings with [transform] of the current ones, atomically: concurrent updates
     * apply one after the other. Throws [java.io.IOException] when the write fails; the stored
     * settings are then unchanged.
     */
    public suspend fun update(transform: (SleepPreferences) -> SleepPreferences)
}
