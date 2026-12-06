package com.dardan.sleepguard.feature.profile

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dardan.sleepguard.core.designsystem.Radii
import com.dardan.sleepguard.core.designsystem.SleepGuardTheme
import com.dardan.sleepguard.core.designsystem.Spacing
import com.dardan.sleepguard.core.domain.profile.SleepProfile
import com.dardan.sleepguard.feature.profile.ProfileEditorUiState.Content

/** What the editor asks for; the route maps each to the ViewModel. */
internal class ProfileEditorActions(
    val onChanged: ((SleepProfile) -> SleepProfile) -> Unit,
    val onTextChanged: (ProfileTextField, String) -> Unit,
    val onNext: () -> Unit,
    val onBack: () -> Unit,
    val onSave: () -> Unit,
    val onClose: () -> Unit,
    val onAlertDismissed: () -> Unit
)

/**
 * The profile editor (iOS's sheet): Close and Skip on top, the page, then the privacy note, the
 * page dots, Continue (Save Profile on the last page) and Back.
 */
@Composable
internal fun ProfileEditorScreen(state: ProfileEditorUiState, actions: ProfileEditorActions) {
    Column(Modifier.fillMaxSize().background(SleepGuardTheme.palette.bgPrimary)) {
        when (val content = state.content) {
            Content.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }

            is Content.Editing -> {
                EditorBar(content.page, actions)
                key(content.page) {
                    Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
                        ProfilePageContent(content, actions)
                        Spacer(Modifier.height(40.dp))
                    }
                }
                EditorControls(content.page, actions)
            }
        }
    }
    if (state.alert == ProfileEditorAlert.SAVE_FAILED) {
        AlertDialog(
            onDismissRequest = actions.onAlertDismissed,
            confirmButton = {
                TextButton(onClick = actions.onAlertDismissed) { Text(stringResource(R.string.profile_ok)) }
            },
            title = { Text(stringResource(R.string.profile_save_failed_title)) },
            text = { Text(stringResource(R.string.profile_save_failed_message)) }
        )
    }
}

/** Close on the left, Skip on the right (not on the last page). */
@Composable
private fun EditorBar(page: ProfilePage, actions: ProfileEditorActions) {
    val palette = SleepGuardTheme.palette
    Row(
        Modifier.fillMaxWidth().heightIn(min = 56.dp).padding(horizontal = Spacing.s),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = actions.onClose) {
            Icon(
                painterResource(R.drawable.ic_profile_close),
                contentDescription = stringResource(R.string.profile_close),
                tint = palette.textSecondary
            )
        }
        Spacer(Modifier.weight(1f))
        if (!page.isLast) {
            TextButton(onClick = actions.onNext) {
                Text(
                    stringResource(R.string.profile_skip),
                    color = palette.textSecondary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

@Composable
private fun EditorControls(page: ProfilePage, actions: ProfileEditorActions) {
    val palette = SleepGuardTheme.palette
    Column(
        Modifier.fillMaxWidth().padding(start = Spacing.l, end = Spacing.l, bottom = Spacing.xl),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Spacing.m)
    ) {
        Row(
            Modifier
                .border(BorderStroke(1.dp, palette.scoreGreen.copy(alpha = 0.4f)), CircleShape)
                .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(painterResource(R.drawable.ic_profile_lock), null, Modifier.size(12.dp), tint = palette.scoreGreen)
            Text(stringResource(R.string.profile_privacy_notice), color = palette.scoreGreen, fontSize = 11.sp)
        }
        PageDots(page)
        Button(
            onClick = if (page.isLast) actions.onSave else actions.onNext,
            shape = Radii.card,
            colors = ButtonDefaults.buttonColors(
                containerColor = if (page.isLast) palette.textPrimary else palette.accent,
                contentColor = palette.bgPrimary
            ),
            modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp)
        ) {
            Text(
                stringResource(if (page.isLast) R.string.profile_save else R.string.profile_continue),
                fontSize = 17.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
        if (!page.isFirst) {
            TextButton(onClick = actions.onBack) {
                Text(stringResource(R.string.profile_back), color = palette.textSecondary, fontSize = 15.sp)
            }
        }
    }
}

/** Where you are: the current page is a wide pill. Decorative: the page's title says where you are. */
@Composable
private fun PageDots(current: ProfilePage) {
    val palette = SleepGuardTheme.palette
    Row(horizontalArrangement = Arrangement.spacedBy(Spacing.s), modifier = Modifier.clearAndSetSemantics {}) {
        for (page in ProfilePage.entries) {
            Box(
                Modifier
                    .width(if (page == current) 24.dp else 8.dp)
                    .height(8.dp)
                    .background(if (page == current) palette.accent else palette.bgCard, RoundedCornerShape(4.dp))
            )
        }
    }
}
