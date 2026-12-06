package com.dardan.sleepguard.core.testing

import com.dardan.sleepguard.core.domain.config.AppConfig
import com.dardan.sleepguard.core.domain.port.AppConfigSource

class FakeAppConfigSourceTest : AppConfigSourceContract() {
    override fun createSource(defaults: AppConfig): AppConfigSource = FakeAppConfigSource(defaults)
}
