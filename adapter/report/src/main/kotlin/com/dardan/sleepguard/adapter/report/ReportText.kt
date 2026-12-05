package com.dardan.sleepguard.adapter.report

import java.util.Locale
import kotlin.time.Duration

/** The report's numbers as text (SleepGuard's report). */
internal object ReportText {
    private const val SECONDS_PER_HOUR = 3600
    private const val SECONDS_PER_MINUTE = 60

    /** "1:02:03", or "2:03" under an hour. */
    fun duration(duration: Duration): String {
        val total = duration.inWholeSeconds.toInt()
        val hours = total / SECONDS_PER_HOUR
        val minutes = total % SECONDS_PER_HOUR / SECONDS_PER_MINUTE
        val seconds = total % SECONDS_PER_MINUTE
        return if (hours > 0) {
            String.format(Locale.ROOT, "%d:%02d:%02d", hours, minutes, seconds)
        } else {
            String.format(Locale.ROOT, "%d:%02d", minutes, seconds)
        }
    }

    /** "42%". */
    fun percent(value: Double): String = String.format(Locale.ROOT, "%.0f%%", value)
}
