package com.dardan.sleepguard.core.designsystem

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import java.util.Locale
import kotlin.time.Duration

/** "7h 12 mins", or "45 mins" under an hour: the iOS app's `DurationText.hoursAndMinutes`. */
@Composable
public fun hoursAndMinutes(duration: Duration): String {
    val hours = duration.inWholeHours.toInt()
    val minutes = (duration.inWholeMinutes % MINUTES_PER_HOUR).toInt()
    val minutesText = pluralStringResource(R.plurals.designsystem_minutes, minutes, minutes)
    return if (hours > 0) stringResource(R.string.designsystem_hours_minutes, hours, minutesText) else minutesText
}

/** "8:24:13", or "4:05" under an hour. */
public fun clock(duration: Duration): String {
    val total = duration.inWholeSeconds
    val hours = total / SECONDS_PER_HOUR
    val minutes = total % SECONDS_PER_HOUR / SECONDS_PER_MINUTE
    val seconds = total % SECONDS_PER_MINUTE
    return if (hours > 0) {
        String.format(Locale.ROOT, "%d:%02d:%02d", hours, minutes, seconds)
    } else {
        String.format(Locale.ROOT, "%d:%02d", minutes, seconds)
    }
}

private const val MINUTES_PER_HOUR = 60
private const val SECONDS_PER_MINUTE = 60
private const val SECONDS_PER_HOUR = 3600
