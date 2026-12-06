package com.dardan.sleepguard.adapter.remoteconfig

import com.dardan.sleepguard.core.domain.config.AppConfig
import com.dardan.sleepguard.core.domain.port.AppConfigSource
import com.dardan.sleepguard.core.testing.AppConfigSourceContract

class BuiltInAppConfigSourceTest : AppConfigSourceContract() {
    override fun createSource(defaults: AppConfig): AppConfigSource = BuiltInAppConfigSource(defaults)
}
