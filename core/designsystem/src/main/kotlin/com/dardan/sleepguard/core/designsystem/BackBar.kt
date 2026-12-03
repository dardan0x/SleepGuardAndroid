package com.dardan.sleepguard.core.designsystem

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/** A pushed screen's top row: Back, then the screen's title. */
@Composable
public fun BackBar(title: String?, onBack: () -> Unit, modifier: Modifier = Modifier) {
    Row(modifier.padding(horizontal = Spacing.s), verticalAlignment = Alignment.CenterVertically) {
        TextButton(onClick = onBack) { Text(stringResource(R.string.designsystem_back)) }
        if (title != null) {
            Text(
                title,
                color = SleepGuardTheme.palette.textPrimary,
                fontSize = 17.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.semantics { heading() }
            )
        }
    }
}
