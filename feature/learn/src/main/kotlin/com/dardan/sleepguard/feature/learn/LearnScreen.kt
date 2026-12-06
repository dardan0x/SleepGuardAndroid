package com.dardan.sleepguard.feature.learn

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dardan.sleepguard.core.designsystem.Radii
import com.dardan.sleepguard.core.designsystem.SleepGuardPalette
import com.dardan.sleepguard.core.designsystem.SleepGuardTheme
import com.dardan.sleepguard.core.designsystem.Spacing

/**
 * The Learn tab (iOS's `LearnContent`): its title, then the brand's Learn page, or "No content
 * available." when the brand has no [url]. The page can't sit inside the tab without a web view
 * and the `INTERNET` permission, so Open Learn hands [url] to [onOpen], which the app opens in a
 * Custom Tab. No ViewModel: the screen shows one value fixed by the brand, and holds no state.
 */
@Composable
public fun LearnScreen(url: String?, onOpen: (String) -> Unit) {
    val palette = SleepGuardTheme.palette
    Column(Modifier.fillMaxSize()) {
        Text(
            stringResource(R.string.learn_title),
            color = palette.textPrimary,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = Spacing.m, vertical = Spacing.s).semantics { heading() }
        )
        Box(Modifier.fillMaxSize().padding(Spacing.xl), contentAlignment = Alignment.Center) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(Spacing.m)
            ) {
                Icon(
                    painterResource(R.drawable.ic_learn_book),
                    contentDescription = null,
                    tint = palette.textTertiary,
                    modifier = Modifier.size(48.dp)
                )
                Text(
                    stringResource(if (url == null) R.string.learn_no_content else R.string.learn_intro),
                    color = palette.textSecondary,
                    fontSize = 17.sp,
                    textAlign = TextAlign.Center
                )
                if (url != null) {
                    Button(
                        onClick = { onOpen(url) },
                        shape = Radii.card,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = palette.accent,
                            contentColor = palette.bgPrimary
                        ),
                        modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp)
                    ) {
                        Text(stringResource(R.string.learn_open), fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}

@Preview(heightDp = 600)
@Composable
private fun NoPagePreview() = SleepGuardTheme(SleepGuardPalette) { LearnScreen(url = null, onOpen = {}) }

@Preview(heightDp = 600)
@Composable
private fun PagePreview() = SleepGuardTheme(SleepGuardPalette) {
    LearnScreen(url = "https://example.com/learn", onOpen = {})
}
