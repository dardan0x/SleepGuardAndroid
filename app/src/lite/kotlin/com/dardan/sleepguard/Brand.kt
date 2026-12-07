package com.dardan.sleepguard

import androidx.compose.ui.graphics.Color
import com.dardan.sleepguard.core.designsystem.SleepGuardPalette
import com.dardan.sleepguard.core.domain.config.LearnTab

/** SleepGuard Lite: SleepGuard's palette with a teal identity (the iOS Lite brand's colours); no Health
 * Connect, no Snore Interrupter.
 */
object Brand {
    val configuration: BrandConfiguration = BrandConfiguration(
        palette = SleepGuardPalette.copy(
            bgPrimary = Color(0xFF0B1A1A),
            bgCard = Color(0xFF16302F),
            bgElevated = Color(0xFF244240),
            border = Color(0xFF2A4A47),
            accent = Color(0xFF2EC4B6)
        ),
        health = null,
        interrupter = null,
        learn = LearnTab(isVisible = false, url = null)
    )
}
