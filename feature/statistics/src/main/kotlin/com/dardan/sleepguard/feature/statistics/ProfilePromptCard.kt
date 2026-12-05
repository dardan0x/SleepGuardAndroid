package com.dardan.sleepguard.feature.statistics

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dardan.sleepguard.core.designsystem.Radii
import com.dardan.sleepguard.core.designsystem.SleepGuardTheme
import com.dardan.sleepguard.core.designsystem.Spacing

/** The card asking for the profile ("Make this yours", iOS's): Set Up Profile opens the editor; Close dismisses it. */
@Composable
internal fun ProfilePromptCard(onOpen: () -> Unit, onDismiss: () -> Unit) {
    val palette = SleepGuardTheme.palette
    Column(
        Modifier.fillMaxWidth().background(palette.bgCard, Radii.card).padding(start = Spacing.m, bottom = Spacing.xs),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                stringResource(R.string.statistics_profile_prompt_title),
                color = palette.textPrimary,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = onDismiss) {
                Icon(
                    painterResource(R.drawable.ic_statistics_close),
                    contentDescription = stringResource(R.string.statistics_profile_prompt_close),
                    tint = palette.textTertiary,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
        Text(
            stringResource(R.string.statistics_profile_prompt_subtitle),
            color = palette.textSecondary,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(end = Spacing.m)
        )
        TextButton(onClick = onOpen) {
            Text(
                stringResource(R.string.statistics_profile_prompt_action),
                color = palette.accent,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}
