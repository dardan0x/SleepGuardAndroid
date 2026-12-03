package com.dardan.sleepguard

import com.dardan.sleepguard.core.designsystem.Palette

/**
 * What differs between brands at runtime, read only here in `:app` (brands.md).
 * No defaults: a brand that forgets a field doesn't compile. Fields arrive with
 * the features that need them (tabs, Health Connect, the Snore Interrupter).
 */
data class BrandConfiguration(val palette: Palette)
