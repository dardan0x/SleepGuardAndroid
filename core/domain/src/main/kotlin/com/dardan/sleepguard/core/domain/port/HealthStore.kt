package com.dardan.sleepguard.core.domain.port

import com.dardan.sleepguard.core.domain.model.Night
import com.dardan.sleepguard.core.domain.model.NightSummary

/**
 * The phone's health store (Health Connect), in the brands that have one: whether it can be
 * used, whether the app may write sleep, and a saved night written to it. Asking the user for
 * access is a system screen, so it belongs to the app's screens, not to this port.
 */
public interface HealthStore {
    /** The store is on this phone and usable (installed and up to date). Never throws. */
    public fun isAvailable(): Boolean

    /**
     * The user allows the app to write sleep; false when the store isn't available. Throws
     * [java.io.IOException] when the store can't be asked.
     */
    public suspend fun canWrite(): Boolean

    /**
     * Writes [night] as one sleep session, with [summary]'s snoring in its notes. Writing the
     * same night again replaces it. Throws [java.io.IOException] when the store can't be
     * reached, and [SecurityException] when writing sleep isn't allowed.
     */
    public suspend fun write(night: Night, summary: NightSummary)
}
