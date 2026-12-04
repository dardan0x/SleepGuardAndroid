package com.dardan.sleepguard.feature.nightdetail

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dardan.sleepguard.core.designsystem.Radii
import com.dardan.sleepguard.core.designsystem.SleepGuardTheme
import com.dardan.sleepguard.core.designsystem.Spacing
import com.dardan.sleepguard.core.designsystem.clock
import com.dardan.sleepguard.core.domain.model.SnoreIntensity
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

/** One event in the player's list: its times, length and loudness; the playing one highlighted. */
@Composable
internal fun PlayerEventRow(clip: PlayerClip, isActive: Boolean, isPlaying: Boolean, onTap: () -> Unit) {
    val palette = SleepGuardTheme.palette
    val end = clip.start.plusMillis(clip.duration.inWholeMilliseconds)
    Row(
        Modifier
            .fillMaxWidth()
            .background(if (isActive) palette.accent.copy(alpha = 0.10f) else palette.bgCard, Radii.card)
            .clickable(onClick = onTap)
            .semantics { selected = isActive }
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Spacer(Modifier.size(10.dp).background(palette.eventColor(clip.category, clip.intensity), CircleShape))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                "${shortTime(clip.start)} – ${shortTime(end)}",
                color = if (isActive) palette.accent else palette.textPrimary,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                "${clock(clip.duration)} · ${stringResource(clip.intensity.label)}",
                color = palette.textSecondary,
                fontSize = 12.sp
            )
        }
        if (isActive && isPlaying) {
            Icon(
                painterResource(R.drawable.ic_player_waveform),
                null,
                tint = palette.accent,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

/** The event has no clip (or it can't be read). */
@Composable
internal fun NoAudioCard(clip: PlayerClip) {
    val palette = SleepGuardTheme.palette
    Column(
        Modifier.fillMaxWidth().background(palette.bgCard, Radii.card).padding(Spacing.xl),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Spacing.m)
    ) {
        Icon(
            painterResource(R.drawable.ic_player_no_audio),
            null,
            tint = palette.textTertiary,
            modifier = Modifier.size(44.dp)
        )
        Text(
            stringResource(R.string.player_no_audio_title),
            color = palette.textPrimary,
            fontSize = 18.sp,
            fontWeight = FontWeight.SemiBold
        )
        Text(
            stringResource(R.string.player_no_audio_message),
            color = palette.textSecondary,
            fontSize = 14.sp,
            textAlign = TextAlign.Center
        )
        Text(
            "${shortTime(clip.start)} · ${clock(clip.duration)} · ${stringResource(clip.intensity.label)}",
            color = palette.textTertiary,
            fontSize = 13.sp,
            modifier = Modifier.padding(top = Spacing.xs)
        )
    }
}

/** "11:42 PM" in the device's zone and locale. */
@Composable
internal fun shortTime(instant: Instant, zone: ZoneId = ZoneId.systemDefault()): String {
    val locale = LocalConfiguration.current.locales[0]
    val format = remember(locale) { DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT).withLocale(locale) }
    return format.format(instant.atZone(zone))
}

@get:StringRes
internal val SnoreIntensity.label: Int
    get() = when (this) {
        SnoreIntensity.QUIET -> R.string.player_intensity_quiet
        SnoreIntensity.LIGHT -> R.string.player_intensity_light
        SnoreIntensity.LOUD -> R.string.player_intensity_loud
        SnoreIntensity.EPIC -> R.string.player_intensity_epic
    }
