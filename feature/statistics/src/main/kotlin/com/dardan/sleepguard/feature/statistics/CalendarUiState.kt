package com.dardan.sleepguard.feature.statistics

import com.dardan.sleepguard.core.domain.model.NightSummary
import com.dardan.sleepguard.core.domain.rules.CalendarMonth
import java.time.LocalDate
import java.time.ZoneId

/** The calendar: loading, or a month with the selected day. */
public sealed interface CalendarUiState {
    public data object Loading : CalendarUiState

    public data class Loaded(
        /** The month shown, with its nights and their counts. */
        val month: CalendarMonth,
        val selectedDay: LocalDate,
        /** The first night that started on [selectedDay]; `null` without one. */
        val selectedNight: NightSummary?,
        /** Every night: the grid shows neighbouring months' days too. */
        val nights: List<NightSummary>,
        val zone: ZoneId
    ) : CalendarUiState
}
