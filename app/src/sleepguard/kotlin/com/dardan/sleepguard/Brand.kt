package com.dardan.sleepguard

import com.dardan.sleepguard.adapter.health.HealthAdapters
import com.dardan.sleepguard.core.designsystem.SleepGuardPalette

/** SleepGuard: the full app, in its own colours, with Health Connect. */
object Brand {
    val configuration: BrandConfiguration = BrandConfiguration(
        palette = SleepGuardPalette,
        health = HealthCapability(
            store = { HealthAdapters(it, it.getString(R.string.app_name)).store },
            requestAccess = HealthAdapters.requestAccess
        )
    )
}
