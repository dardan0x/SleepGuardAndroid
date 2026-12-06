package com.dardan.sleepguard.feature.nightdetail

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dardan.sleepguard.core.designsystem.Palette
import com.dardan.sleepguard.core.designsystem.Radii
import com.dardan.sleepguard.core.designsystem.SleepGuardTheme
import com.dardan.sleepguard.core.designsystem.Spacing
import com.dardan.sleepguard.core.designsystem.clock
import com.dardan.sleepguard.core.domain.model.SnoreIntensity
import com.dardan.sleepguard.core.domain.model.SoundCategory
import com.dardan.sleepguard.core.domain.rules.EventFilter
import com.dardan.sleepguard.core.domain.rules.EventListRow
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

/**
 * One event (or snoring episode): kind, start time, length; tap to play. Read as "Snoring, 23:15,
 * 2:30". [onShare], when given, adds Share for its clip.
 */
@Composable
internal fun EventRow(row: EventListRow, zone: ZoneId, onPlay: () -> Unit, onShare: (() -> Unit)? = null) {
    val palette = SleepGuardTheme.palette
    val locale = LocalConfiguration.current.locales[0]
    val time = remember(row.start, zone, locale) {
        DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT).withLocale(locale).format(row.start.atZone(zone))
    }
    val length = clock(row.duration)
    val kind = stringResource(row.category.label)
    Row(
        Modifier.fillMaxWidth().background(palette.bgCard, Radii.card),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .clickable(onClickLabel = stringResource(R.string.nightdetail_play_event), onClick = onPlay)
                .clearAndSetSemantics { contentDescription = "$kind, $time, $length" }
                .padding(horizontal = Spacing.m, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Spacer(Modifier.size(10.dp).background(palette.eventColor(row.category, row.intensity), CircleShape))
            Text(time, color = palette.textPrimary, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            Text(length, color = palette.textSecondary, fontSize = 14.sp, fontWeight = FontWeight.Medium)
        }
        if (onShare != null) {
            IconButton(onClick = onShare) {
                Icon(
                    painterResource(R.drawable.ic_nightdetail_share),
                    contentDescription = stringResource(R.string.nightdetail_share),
                    tint = palette.textTertiary,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

/** The filters on offer, one selected. */
@Composable
internal fun EventFilterChips(filters: List<EventFilter>, selected: EventFilter, onSelect: (EventFilter) -> Unit) {
    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(Spacing.s)) {
        filters.forEach { filter ->
            FilterChip(
                selected = filter == selected,
                onClick = { onSelect(filter) },
                label = { Text(stringResource(filter.title)) }
            )
        }
    }
}

/** One event's colour: snoring by intensity, other kinds by their category colour. */
internal fun Palette.eventColor(category: SoundCategory, intensity: SnoreIntensity): Color = when (category) {
    SoundCategory.SNORING -> when (intensity) {
        SnoreIntensity.QUIET -> snoreQuiet
        SnoreIntensity.LIGHT -> snoreLight
        SnoreIntensity.LOUD -> snoreLoud
        SnoreIntensity.EPIC -> snoreEpic
    }

    SoundCategory.SLEEP_TALKING -> sleepTalking

    SoundCategory.NOISE, SoundCategory.COUGHING, SoundCategory.OTHER -> noise
}

@get:StringRes
internal val SoundCategory.label: Int
    get() = when (this) {
        SoundCategory.SNORING -> R.string.nightdetail_kind_snoring
        SoundCategory.SLEEP_TALKING -> R.string.nightdetail_kind_sleep_talking
        SoundCategory.COUGHING -> R.string.nightdetail_kind_coughing
        SoundCategory.NOISE, SoundCategory.OTHER -> R.string.nightdetail_kind_noise
    }

@get:StringRes
internal val EventFilter.title: Int
    get() = when (this) {
        EventFilter.ALL -> R.string.nightdetail_filter_all
        EventFilter.SNORING -> R.string.nightdetail_filter_snoring
        EventFilter.SLEEP_TALKING -> R.string.nightdetail_filter_sleep_talking
        EventFilter.NOISE -> R.string.nightdetail_filter_noise
    }

/** A format with one count: "SNORING EVENTS · 4". */
@get:StringRes
internal val EventFilter.listTitle: Int
    get() = when (this) {
        EventFilter.ALL -> R.string.nightdetail_events_all
        EventFilter.SNORING -> R.string.nightdetail_events_snoring
        EventFilter.SLEEP_TALKING -> R.string.nightdetail_events_sleep_talking
        EventFilter.NOISE -> R.string.nightdetail_events_noise
    }
