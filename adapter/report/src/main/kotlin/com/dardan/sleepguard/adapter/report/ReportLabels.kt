package com.dardan.sleepguard.adapter.report

import android.content.res.Resources
import com.dardan.sleepguard.core.domain.model.SleepStage
import com.dardan.sleepguard.core.domain.model.SnoreIntensity
import com.dardan.sleepguard.core.domain.model.StageStats
import com.dardan.sleepguard.core.domain.report.NightReport

/** The report's words for its values. */
internal fun Resources.rating(rating: NightReport.Rating): String = getString(
    when (rating) {
        NightReport.Rating.EXCELLENT -> R.string.report_rating_excellent
        NightReport.Rating.FAIR -> R.string.report_rating_fair
        NightReport.Rating.POOR -> R.string.report_rating_poor
    }
)

internal fun Resources.kind(kind: NightReport.Kind): String = getString(
    when (kind) {
        NightReport.Kind.SNORING -> R.string.report_kind_snoring
        NightReport.Kind.SLEEP_TALKING -> R.string.report_kind_sleep_talking
        NightReport.Kind.NOISE -> R.string.report_kind_noise
    }
)

internal fun Resources.intensity(intensity: SnoreIntensity): String = getString(
    when (intensity) {
        SnoreIntensity.QUIET -> R.string.report_intensity_quiet
        SnoreIntensity.LIGHT -> R.string.report_intensity_light
        SnoreIntensity.LOUD -> R.string.report_intensity_loud
        SnoreIntensity.EPIC -> R.string.report_intensity_epic
    }
)

/** The stage's share of the staged time, 0…100. */
internal fun StageStats.percent(stage: SleepStage): Double = when (stage) {
    SleepStage.DEEP -> deepPct
    SleepStage.LIGHT -> lightPct
    SleepStage.REM -> remPct
    SleepStage.AWAKE -> awakePct
}
