package com.dardan.sleepguard.feature.recording

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dardan.sleepguard.core.designsystem.Radii
import com.dardan.sleepguard.core.designsystem.SleepGuardTheme
import com.dardan.sleepguard.core.designsystem.Spacing
import com.dardan.sleepguard.core.domain.interrupter.SnoreInterrupterMode

/** The prestart's Snore Interrupter row (its mode; opens the sheet), and the note under it. */
@Composable
internal fun InterrupterRow(mode: SnoreInterrupterMode, onClick: () -> Unit) {
    val palette = SleepGuardTheme.palette
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            Modifier.fillMaxWidth()
                .background(palette.bgCard, Radii.card)
                .clickable(role = Role.Button, onClick = onClick)
                .heightIn(min = 48.dp)
                .padding(horizontal = Spacing.m, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            DecorativeIcon(R.drawable.ic_interrupter_timer, palette.accent)
            // With large text, the mode moves under the title rather than break a word of it.
            FlowRow(
                Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                itemVerticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    stringResource(R.string.interrupter_title),
                    color = palette.textPrimary,
                    fontSize = 16.sp,
                    modifier = Modifier.weight(1f)
                )
                Text(stringResource(mode.label()), color = palette.textSecondary, fontSize = 16.sp)
            }
            DecorativeIcon(R.drawable.ic_interrupter_chevron, palette.textTertiary, size = 18.dp)
        }
        Text(
            stringResource(R.string.interrupter_row_helper),
            color = palette.textTertiary,
            fontSize = 14.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

/** An icon that only decorates: hidden from accessibility. */
@Composable
internal fun DecorativeIcon(@DrawableRes icon: Int, tint: Color, modifier: Modifier = Modifier, size: Dp = 20.dp) {
    Icon(painterResource(icon), contentDescription = null, tint = tint, modifier = modifier.size(size))
}
