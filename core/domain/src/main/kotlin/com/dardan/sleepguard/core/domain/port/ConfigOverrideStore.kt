package com.dardan.sleepguard.core.domain.port

import com.dardan.sleepguard.core.domain.config.ConfigOverrides
import kotlinx.coroutines.flow.Flow

/**
 * The Debug Config screen's overrides (debug builds only). Flags, tabs and Learn are kept until
 * reset, across launches. The update gate is kept only while the process lives, as on iOS: a
 * mocked required update, which blocks the app and its Settings, ends with the process.
 */
public interface ConfigOverrideStore {
    /** The overrides now and after every change; [ConfigOverrides.NONE] before any. Never fails. */
    public fun observe(): Flow<ConfigOverrides>

    /**
     * Replaces the overrides with [transform] of the current ones, atomically. Throws
     * [java.io.IOException] when the write fails; the overrides are then unchanged.
     */
    public suspend fun update(transform: (ConfigOverrides) -> ConfigOverrides)
}
