package com.dardan.sleepguard.core.testing

import com.dardan.sleepguard.core.domain.config.AppConfig
import com.dardan.sleepguard.core.domain.port.AppConfigSource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

/**
 * Remote configuration in memory: [current] is in effect; [fetched], when set, is what the next
 * refresh puts in effect (a remote change). [refreshes] counts the fetches.
 */
public class FakeAppConfigSource(initial: AppConfig = AppConfig.defaults(learn = null)) : AppConfigSource {
    public val current: MutableStateFlow<AppConfig> = MutableStateFlow(initial)
    public var fetched: AppConfig? = null
    public var refreshes: Int = 0
        private set

    override fun observe(): Flow<AppConfig> = current

    override suspend fun refresh() {
        refreshes++
        fetched?.let { current.value = it }
    }
}
