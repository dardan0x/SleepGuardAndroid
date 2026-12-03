package com.dardan.sleepguard.core.designsystem

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp

/**
 * A whole-screen message: empty, not found, or an error. [action] adds a
 * button, such as "Try Again".
 */
@Composable
public fun MessageState(title: String, message: String, modifier: Modifier = Modifier, action: MessageAction? = null) {
    val palette = SleepGuardTheme.palette
    Column(
        modifier = modifier.fillMaxSize().padding(Spacing.xl),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Spacing.m, Alignment.CenterVertically)
    ) {
        Text(
            title,
            color = palette.textPrimary,
            fontSize = 20.sp,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center,
            modifier = Modifier.semantics { heading() }
        )
        Text(message, color = palette.textSecondary, fontSize = 15.sp, textAlign = TextAlign.Center)
        if (action != null) Button(onClick = action.onClick) { Text(action.label) }
    }
}

/** A button under a [MessageState]. */
public class MessageAction(public val label: String, public val onClick: () -> Unit)
