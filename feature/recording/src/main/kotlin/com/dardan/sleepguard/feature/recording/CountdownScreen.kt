package com.dardan.sleepguard.feature.recording

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dardan.sleepguard.core.designsystem.SleepGuardTheme
import com.dardan.sleepguard.core.designsystem.Spacing
import com.dardan.sleepguard.core.domain.recording.RecordingDelay

/** The start delay, connected to its ViewModel. Leaving the screen is the app's, on the night's state. */
@Composable
public fun CountdownRoute(viewModel: CountdownViewModel) {
    val seconds by viewModel.seconds.collectAsStateWithLifecycle()
    CountdownScreen(seconds, onCancel = viewModel::onCancel, onStartNow = viewModel::onStartNow)
}

/** While the start delay runs: the time left, Cancel, and Start now. */
@Composable
internal fun CountdownScreen(seconds: Int, onCancel: () -> Unit, onStartNow: () -> Unit) {
    val palette = SleepGuardTheme.palette
    val label = stringResource(R.string.recording_countdown_label)
    val time = RecordingDelay.countdownText(seconds)
    Column(
        Modifier.fillMaxSize().background(palette.bgPrimary).padding(horizontal = Spacing.xl, vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.weight(1f))
        Column(
            Modifier.clearAndSetSemantics { contentDescription = "$label $time" },
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(Spacing.m)
        ) {
            Text(MOON_AND_STARS, fontSize = 56.sp, color = palette.accent)
            Text(label, color = palette.textSecondary, fontSize = 20.sp, fontWeight = FontWeight.Medium)
            Text(time, color = palette.textPrimary, fontSize = 72.sp, fontWeight = FontWeight.Thin)
        }
        Spacer(Modifier.weight(1f))
        OutlinedButton(
            onClick = onCancel,
            modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
            shape = CircleShape,
            border = BorderStroke(1.dp, palette.border),
            colors = ButtonDefaults.outlinedButtonColors(containerColor = palette.bgCard)
        ) {
            Text(
                stringResource(R.string.recording_action_cancel),
                color = palette.textPrimary,
                fontSize = 17.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
        Spacer(Modifier.height(Spacing.m))
        Button(
            onClick = onStartNow,
            modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
            shape = CircleShape,
            colors = ButtonDefaults.buttonColors(containerColor = palette.accent)
        ) {
            Text(
                stringResource(R.string.recording_action_start_now),
                color = palette.textPrimary,
                fontSize = 17.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

private const val MOON_AND_STARS = "☾"
