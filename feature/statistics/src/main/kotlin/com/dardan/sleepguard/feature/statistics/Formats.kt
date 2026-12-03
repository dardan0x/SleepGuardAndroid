package com.dardan.sleepguard.feature.statistics

import android.text.format.DateFormat
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale

/** The configuration's locale; read here so a locale change redraws (Lint `NonObservableLocale`). */
@Composable
internal fun currentLocale(): Locale = LocalConfiguration.current.locales[0]

/**
 * A formatter for [skeleton] ("MMMd", "EEEE"), in the locale's own field order
 * and punctuation ("Nov 9" or "9 Nov").
 */
@Composable
internal fun rememberDateFormat(skeleton: String): DateTimeFormatter {
    val locale = currentLocale()
    return remember(locale, skeleton) {
        DateTimeFormatter.ofPattern(DateFormat.getBestDateTimePattern(locale, skeleton), locale)
    }
}

/** The locale's short time: "11:10 PM" or "23:10". */
@Composable
internal fun rememberTimeFormat(): DateTimeFormatter {
    val locale = currentLocale()
    return remember(locale) { DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT).withLocale(locale) }
}

/** Date skeletons, as the iOS screens format them. */
internal object Skeleton {
    const val WEEKDAY_NARROW = "EEEEE"
    const val WEEKDAY_SHORT = "EEE"
    const val WEEKDAY_LONG = "EEEE"
    const val DAY = "d"
    const val MONTH_DAY = "MMMd"
    const val MONTH_YEAR = "MMMMy"
    const val WEEKDAY_MONTH_DAY = "EEEEMMMd"
    const val WEEKDAY_LONG_DATE = "EEEEMMMMd"
}
