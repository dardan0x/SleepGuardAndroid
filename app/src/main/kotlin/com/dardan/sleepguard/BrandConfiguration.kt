package com.dardan.sleepguard

import android.content.Context
import androidx.activity.result.contract.ActivityResultContract
import com.dardan.sleepguard.core.designsystem.Palette
import com.dardan.sleepguard.core.domain.port.HealthStore

/**
 * What differs between brands at runtime, read only here in `:app` (brands.md).
 * No defaults: a brand that forgets a field doesn't compile. Fields arrive with
 * the features that need them (tabs, the Snore Interrupter).
 */
data class BrandConfiguration(
    val palette: Palette,
    /** Health Connect; `null` in a brand without it, which doesn't link `:adapter:health`. */
    val health: HealthCapability?
)

/**
 * A brand's health store: built once from the app's context, and the system screen that asks
 * the user for access to it (true when the app may write sleep).
 */
class HealthCapability(val store: (Context) -> HealthStore, val requestAccess: ActivityResultContract<Unit, Boolean>)
