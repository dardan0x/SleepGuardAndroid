package com.dardan.sleepguard.core.domain.port

import com.dardan.sleepguard.core.domain.config.AppConfig
import kotlinx.coroutines.flow.Flow

/** Remote configuration (ADR 0017): the values in effect, and fetching new ones. */
public interface AppConfigSource {
    /**
     * The values in effect now and after every refresh that changes them: the last fetched values,
     * or the built-in ones before any fetch. A value that is missing or can't be read is its
     * built-in one. Never fails.
     */
    public fun observe(): Flow<AppConfig>

    /**
     * Fetches the latest values and puts them in effect. A fetch that fails (offline, throttled,
     * no remote service configured) keeps the values in effect, as on iOS; it throws nothing.
     */
    public suspend fun refresh()
}
