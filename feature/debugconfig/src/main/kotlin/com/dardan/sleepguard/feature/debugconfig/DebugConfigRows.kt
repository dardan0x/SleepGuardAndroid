package com.dardan.sleepguard.feature.debugconfig

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dardan.sleepguard.core.designsystem.Radii
import com.dardan.sleepguard.core.designsystem.SleepGuardTheme
import com.dardan.sleepguard.core.designsystem.Spacing

private val RowHeight = 48.dp

/** A titled group of rows on a card. */
@Composable
internal fun DebugSection(title: String, content: @Composable () -> Unit) {
    val palette = SleepGuardTheme.palette
    Column {
        Text(
            title,
            color = palette.textTertiary,
            fontSize = 13.sp,
            modifier = Modifier.padding(start = Spacing.xs, bottom = Spacing.s).semantics { heading() }
        )
        Column(
            Modifier.fillMaxWidth().background(palette.bgCard, Radii.card).padding(horizontal = Spacing.m)
        ) { content() }
    }
}

/** A title and a switch; the whole row toggles. */
@Composable
internal fun DebugToggleRow(title: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        Modifier.fillMaxWidth().heightIn(min = RowHeight)
            .toggleable(checked, role = Role.Switch, onValueChange = onChange),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, color = SleepGuardTheme.palette.textPrimary, fontSize = 16.sp, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = null)
    }
}

/** iOS's stepper: the order, with a button either side of it. */
@Composable
internal fun DebugOrderRow(order: Int, onChange: (Int) -> Unit) {
    val down = stringResource(R.string.debug_config_order_down)
    val up = stringResource(R.string.debug_config_order_up)
    Row(Modifier.fillMaxWidth().heightIn(min = RowHeight), verticalAlignment = Alignment.CenterVertically) {
        Text(
            stringResource(R.string.debug_config_order, order),
            color = SleepGuardTheme.palette.textSecondary,
            fontSize = 15.sp,
            modifier = Modifier.weight(1f)
        )
        TextButton(onClick = { onChange(order - 1) }, Modifier.semantics { contentDescription = down }) {
            Text(stringResource(R.string.debug_config_minus))
        }
        TextButton(onClick = { onChange(order + 1) }, Modifier.semantics { contentDescription = up }) {
            Text(stringResource(R.string.debug_config_plus))
        }
    }
}

/** A text button the width of the card, in the accent colour or the destructive one. */
@Composable
internal fun DebugButton(title: String, onClick: () -> Unit, destructive: Boolean = false, enabled: Boolean = true) {
    val palette = SleepGuardTheme.palette
    TextButton(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier.fillMaxWidth().heightIn(min = RowHeight),
        // The colour as the button's, so a disabled button looks it.
        colors = ButtonDefaults.textButtonColors(
            contentColor = if (destructive) palette.destructive else palette.accent
        )
    ) {
        Text(title, fontSize = 16.sp)
    }
}
