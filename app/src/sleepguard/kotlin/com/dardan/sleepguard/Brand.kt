package com.dardan.sleepguard

import com.dardan.sleepguard.adapter.health.HealthAdapters
import com.dardan.sleepguard.adapter.melodies.MelodyAdapters
import com.dardan.sleepguard.core.designsystem.SleepGuardPalette
import com.dardan.sleepguard.core.domain.config.LearnTab
import kotlinx.coroutines.Dispatchers

/** SleepGuard: the full app, in its own colours, with Health Connect and the Snore Interrupter. */
object Brand {
    val configuration: BrandConfiguration = BrandConfiguration(
        palette = SleepGuardPalette,
        health = HealthCapability(
            store = { HealthAdapters(it, it.getString(R.string.app_name)).store },
            requestAccess = HealthAdapters.requestAccess
        ),
        interrupter = { MelodyAdapters(it, Dispatchers.Main, Dispatchers.IO).sounds },
        learn = LearnTab(isVisible = false, url = null)
    )
}
