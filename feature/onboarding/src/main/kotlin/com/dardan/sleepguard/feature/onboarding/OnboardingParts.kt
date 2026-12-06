package com.dardan.sleepguard.feature.onboarding

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dardan.sleepguard.core.designsystem.SleepGuardTheme
import com.dardan.sleepguard.core.domain.onboarding.OnboardingPage

@Composable
internal fun OnboardingTitle(text: String) {
    Text(
        text,
        color = SleepGuardTheme.palette.textPrimary,
        fontSize = 28.sp,
        fontWeight = FontWeight.Bold,
        lineHeight = 34.sp,
        textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth().semantics { heading() }
    )
}

@Composable
internal fun OnboardingBody(text: String) {
    Text(
        text,
        color = SleepGuardTheme.palette.textSecondary,
        fontSize = 16.sp,
        lineHeight = 22.sp,
        textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth()
    )
}

/** A short line in a pill under a page's text. */
@Composable
internal fun OnboardingBadge(text: String, color: Color, background: Color) {
    Text(
        text,
        color = color,
        fontSize = 13.sp,
        fontWeight = FontWeight.Medium,
        textAlign = TextAlign.Center,
        modifier = Modifier
            .background(background, CircleShape)
            .padding(horizontal = 20.dp, vertical = 10.dp)
    )
}

/** A page's main button: filled, full width; a spinner while asking, a dot once granted. */
@Composable
internal fun OnboardingPrimaryButton(
    title: String,
    onClick: () -> Unit,
    color: Color = SleepGuardTheme.palette.accent,
    busy: Boolean = false,
    showsDot: Boolean = false
) {
    Button(
        onClick = onClick,
        enabled = !busy,
        shape = CircleShape,
        colors = ButtonDefaults.buttonColors(
            containerColor = color,
            contentColor = Color.White,
            disabledContainerColor = color,
            disabledContentColor = Color.White
        ),
        modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp)
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            if (showsDot) Box(Modifier.size(10.dp).background(Color.White, CircleShape))
            if (busy) CircularProgressIndicator(Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
            Text(title, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

/** A page's quiet second button ("Not now"). */
@Composable
internal fun OnboardingSecondaryButton(title: String, onClick: () -> Unit) {
    TextButton(onClick = onClick, modifier = Modifier.heightIn(min = 48.dp)) {
        Text(
            title,
            color = SleepGuardTheme.palette.textSecondary,
            fontSize = 15.sp,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.Center
        )
    }
}

/** Where you are: the current page is a wide pill. Decorative: the page's title says where you are. */
@Composable
internal fun OnboardingDots(pages: List<OnboardingPage>, current: OnboardingPage) {
    val palette = SleepGuardTheme.palette
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.clearAndSetSemantics {}) {
        for (page in pages) {
            Box(
                Modifier
                    .width(if (page == current) 24.dp else 8.dp)
                    .height(8.dp)
                    .background(if (page == current) palette.accent else palette.bgCard, RoundedCornerShape(4.dp))
            )
        }
    }
}
