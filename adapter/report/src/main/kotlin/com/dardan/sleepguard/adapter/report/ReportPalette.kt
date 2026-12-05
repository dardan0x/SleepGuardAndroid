package com.dardan.sleepguard.adapter.report

import com.dardan.sleepguard.core.domain.model.SleepStage
import com.dardan.sleepguard.core.domain.model.SnoreIntensity
import com.dardan.sleepguard.core.domain.report.NightReport

/** The report's printed colours (SleepGuard's report), not the brand's theme: a report reads the same from any app. */
internal object ReportPalette {
    const val WHITE = 0xFFFFFFFF.toInt()
    const val HEADER_HALO = 0x26FFFFFF
    const val HEADER_HALO_INNER = 0x40FFFFFF
    const val HEADER_SUBTITLE = 0xD9FFFFFF.toInt()
    const val GRADIENT_TOP = 0xFF80D9F2.toInt()
    const val GRADIENT_MIDDLE = 0xFF1A73BF.toInt()
    const val GRADIENT_BOTTOM = 0xFF0D2666.toInt()
    const val CARD = 0xFFF0F7FF.toInt()
    const val ROW = 0xFFF5FAFF.toInt()
    const val TEXT_PRIMARY = 0xFF1C1C1F.toInt()
    const val TEXT_SECONDARY = 0xFF738094.toInt()
    const val DIVIDER = 0xFFD9D9DE.toInt()

    fun score(rating: NightReport.Rating): Int = when (rating) {
        NightReport.Rating.EXCELLENT -> 0xFF30D158.toInt()
        NightReport.Rating.FAIR -> 0xFFFF9F0A.toInt()
        NightReport.Rating.POOR -> 0xFFFF453A.toInt()
    }

    fun intensity(intensity: SnoreIntensity): Int = when (intensity) {
        SnoreIntensity.QUIET -> 0xFF8C8C8C.toInt()
        SnoreIntensity.LIGHT -> 0xFFFF9F0A.toInt()
        SnoreIntensity.LOUD -> 0xFFFF453A.toInt()
        SnoreIntensity.EPIC -> 0xFFFF2D55.toInt()
    }

    fun stage(stage: SleepStage): Int = when (stage) {
        SleepStage.DEEP -> 0xFF5E5CE6.toInt()
        SleepStage.LIGHT -> 0xFF0A84FF.toInt()
        SleepStage.REM -> 0xFF64D2FF.toInt()
        SleepStage.AWAKE -> 0xFFFFD60A.toInt()
    }
}
