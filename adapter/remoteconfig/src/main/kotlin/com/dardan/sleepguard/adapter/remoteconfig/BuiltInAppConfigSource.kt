package com.dardan.sleepguard.adapter.remoteconfig

import com.dardan.sleepguard.core.domain.config.AppConfig
import com.dardan.sleepguard.core.domain.port.AppConfigSource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

/** No remote service configured (a brand without its `google-services.json`): the built-in values, always. */
internal class BuiltInAppConfigSource(private val defaults: AppConfig) : AppConfigSource {
    override fun observe(): Flow<AppConfig> = flowOf(defaults)

    override suspend fun refresh() = Unit
}
