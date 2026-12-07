package com.dardan.sleepguard.core.testing

import com.dardan.sleepguard.core.domain.config.ConfigOverrides
import com.dardan.sleepguard.core.domain.port.ConfigOverrideStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

/** Overrides in memory. Set [failure] to make the next updates throw it, changing nothing. */
public class FakeConfigOverrideStore(initial: ConfigOverrides = ConfigOverrides.NONE) : ConfigOverrideStore {
    public val current: MutableStateFlow<ConfigOverrides> = MutableStateFlow(initial)
    public var failure: Exception? = null

    override fun observe(): Flow<ConfigOverrides> = current

    override suspend fun update(transform: (ConfigOverrides) -> ConfigOverrides) {
        failure?.let { throw it }
        current.update(transform)
    }
}
