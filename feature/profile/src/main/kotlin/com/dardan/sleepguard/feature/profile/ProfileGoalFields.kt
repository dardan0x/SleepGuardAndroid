package com.dardan.sleepguard.feature.profile

import android.text.format.DateFormat
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.SliderState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerDefaults
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dardan.sleepguard.core.designsystem.Radii
import com.dardan.sleepguard.core.designsystem.SleepGuardTheme
import com.dardan.sleepguard.core.designsystem.Spacing
import com.dardan.sleepguard.core.domain.profile.SleepProfile
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

/** The bedtime, 22:30 until one is chosen; tapping it opens the system-style time picker. */
@Composable
internal fun BedtimeField(bedtime: LocalTime?, onChange: (LocalTime) -> Unit) {
    val palette = SleepGuardTheme.palette
    val title = stringResource(R.string.profile_field_target_bedtime)
    val shown = bedtime ?: SleepProfile.defaultBedtime
    val text = shown.format(DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT))
    var picking by rememberSaveable { mutableStateOf(false) }
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.s)) {
        ProfileFieldTitle(title, Modifier.clearAndSetSemantics {})
        Text(
            text,
            color = palette.textPrimary,
            fontSize = 17.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier
                .fillMaxWidth()
                .background(palette.bgCard, Radii.small)
                .clickable(role = Role.Button) { picking = true }
                .padding(14.dp)
                .semantics { contentDescription = "$title, $text" }
        )
    }
    if (picking) BedtimeDialog(shown, onDone = { picking = false }, onChange = onChange)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BedtimeDialog(initial: LocalTime, onDone: () -> Unit, onChange: (LocalTime) -> Unit) {
    val state = rememberTimePickerState(
        initialHour = initial.hour,
        initialMinute = initial.minute,
        is24Hour = DateFormat.is24HourFormat(LocalContext.current)
    )
    AlertDialog(
        onDismissRequest = onDone,
        confirmButton = {
            TextButton(onClick = {
                onChange(LocalTime.of(state.hour, state.minute))
                onDone()
            }) { Text(stringResource(R.string.profile_bedtime_ok)) }
        },
        dismissButton = { TextButton(onClick = onDone) { Text(stringResource(R.string.profile_bedtime_cancel)) } },
        text = {
            val palette = SleepGuardTheme.palette
            TimePicker(
                state,
                colors = TimePickerDefaults.colors(
                    clockDialColor = palette.bgCard,
                    selectorColor = palette.accent,
                    periodSelectorSelectedContainerColor = palette.accent,
                    periodSelectorSelectedContentColor = palette.bgPrimary,
                    timeSelectorSelectedContainerColor = palette.accent,
                    timeSelectorSelectedContentColor = palette.bgPrimary
                )
            )
        },
        containerColor = SleepGuardTheme.palette.bgElevated
    )
}

/** Hours of sleep, 4 to 12 by half hours, 7 until one is chosen. Stored when the slider is let go. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun SleepHoursField(hours: Double?, onChange: (Double) -> Unit) {
    val palette = SleepGuardTheme.palette
    val range = SleepProfile.sleepHoursRange
    val slider = remember(hours) {
        SliderState(
            (hours ?: SleepProfile.DEFAULT_SLEEP_HOURS).toFloat(),
            ((range.endInclusive - range.start) / HOURS_STEP).toInt() - 1,
            range.start.toFloat()..range.endInclusive.toFloat()
        )
    }
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.s)) {
        ProfileFieldTitle(stringResource(R.string.profile_field_target_sleep_hours))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Slider(
                slider,
                onValueChange = { slider.value = it },
                onValueChangeFinished = { onChange(slider.value.toDouble()) },
                colors = SliderDefaults.colors(thumbColor = palette.accent, activeTrackColor = palette.accent),
                modifier = Modifier.weight(1f)
            )
            Text(
                stringResource(R.string.profile_sleep_hours, slider.value),
                color = palette.textPrimary,
                fontSize = 17.sp,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.End,
                modifier = Modifier.width(60.dp)
            )
        }
    }
}

private const val HOURS_STEP = 0.5
