package com.dardan.sleepguard.feature.statistics

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.dardan.sleepguard.core.designsystem.CenteredStatTile
import com.dardan.sleepguard.core.designsystem.Legend
import com.dardan.sleepguard.core.designsystem.MonthGrid
import com.dardan.sleepguard.core.designsystem.MonthGridDay
import com.dardan.sleepguard.core.designsystem.MonthHeader
import com.dardan.sleepguard.core.designsystem.ScoreRow
import com.dardan.sleepguard.core.designsystem.SleepGuardTheme
import com.dardan.sleepguard.core.designsystem.Spacing
import com.dardan.sleepguard.core.domain.model.NightId
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.WeekFields

/** What the calendar asks for: month and day changes go to the ViewModel, [onOpenNight] to the app. */
internal class CalendarActions(
    val onPreviousMonth: () -> Unit,
    val onNextMonth: () -> Unit,
    val onToday: () -> Unit,
    val onDaySelected: (LocalDate) -> Unit,
    val onOpenNight: (NightId) -> Unit,
    val onBack: () -> Unit
)

/** The month with each night's loudest snoring, the month's counts, the selected day's night, the legend. */
@Composable
internal fun CalendarScreen(state: CalendarUiState, actions: CalendarActions) {
    PushedScreen(
        stringResource(R.string.statistics_calendar_title),
        actions.onBack,
        loading = state !is CalendarUiState.Loaded
    ) {
        if (state !is CalendarUiState.Loaded) return@PushedScreen
        val firstDay = WeekFields.of(currentLocale()).firstDayOfWeek
        MonthHeader(
            title = rememberDateFormat(Skeleton.MONTH_YEAR).format(state.month.month),
            onPrevious = actions.onPreviousMonth,
            onNext = actions.onNextMonth,
            onToday = actions.onToday
        )
        val days = CalendarDay.grid(state, firstDay)
        MonthGrid(weekdayInitials(firstDay), gridDays(days)) { actions.onDaySelected(days[it].date) }
        MonthStats(state)
        state.selectedNight?.let { night ->
            Column(verticalArrangement = Arrangement.spacedBy(Spacing.s)) {
                SmallCaps(stringResource(R.string.statistics_selected_night))
                ScoreRow(
                    score = night.score,
                    title = rememberDateFormat(Skeleton.WEEKDAY_MONTH_DAY).format(state.selectedDay),
                    subtitle = stringResource(
                        R.string.statistics_dot_separated,
                        stringResource(night.loudestIntensity.loudness),
                        stringResource(R.string.statistics_score_out_of_100, night.score)
                    ),
                    onClick = { actions.onOpenNight(night.id) }
                )
            }
        }
        Legend(snoringLegend())
    }
}

@Composable
private fun MonthStats(state: CalendarUiState.Loaded) {
    val palette = SleepGuardTheme.palette
    Row(horizontalArrangement = Arrangement.spacedBy(Spacing.s)) {
        CenteredStatTile(
            stringResource(R.string.statistics_sessions),
            "${state.month.nights.size}",
            palette.accent,
            Modifier.weight(1f)
        )
        CenteredStatTile(
            stringResource(R.string.statistics_avg_score),
            state.month.averageScore?.toString() ?: "—",
            palette.scoreGreen,
            Modifier.weight(1f)
        )
        CenteredStatTile(
            stringResource(R.string.statistics_loud_nights),
            "${state.month.loudNightCount}",
            palette.snoreLoud,
            Modifier.weight(1f)
        )
    }
}

@Composable
private fun gridDays(days: List<CalendarDay>): List<MonthGridDay> {
    val palette = SleepGuardTheme.palette
    val number = rememberDateFormat(Skeleton.DAY)
    val spoken = rememberDateFormat(Skeleton.WEEKDAY_LONG_DATE)
    return days.map { day ->
        val date = spoken.format(day.date)
        MonthGridDay(
            number = number.format(day.date),
            isInMonth = day.isInMonth,
            isSelected = day.isSelected,
            dot = day.loudest?.let(palette::snoringColor),
            description =
                day.loudest?.let { stringResource(R.string.statistics_and, date, stringResource(it.loudness)) } ?: date
        )
    }
}

/** One-letter weekday names starting on [firstDay]. */
@Composable
private fun weekdayInitials(firstDay: DayOfWeek): List<String> {
    val narrow = rememberDateFormat(Skeleton.WEEKDAY_NARROW)
    return (0L until DayOfWeek.entries.size).map { narrow.format(firstDay.plus(it)) }
}
