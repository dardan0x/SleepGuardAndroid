package com.dardan.sleepguard.feature.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dardan.sleepguard.core.designsystem.Radii
import com.dardan.sleepguard.core.designsystem.SleepGuardTheme
import com.dardan.sleepguard.core.designsystem.Spacing

private val RowHeight = 48.dp

/** A titled group of rows on a card. */
@Composable
internal fun SettingsCard(title: String, content: @Composable () -> Unit) {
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

/** A title on the left and [trailing] on the right, with an optional description below. */
@Composable
internal fun SettingsRow(
    title: String,
    modifier: Modifier = Modifier,
    description: String? = null,
    titleColor: Color = SleepGuardTheme.palette.textPrimary,
    trailing: @Composable () -> Unit = {}
) {
    Column(modifier.fillMaxWidth().heightIn(min = RowHeight).padding(vertical = Spacing.s)) {
        Row(Modifier.fillMaxWidth().heightIn(min = 32.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(title, color = titleColor, fontSize = 16.sp, modifier = Modifier.weight(1f))
            trailing()
        }
        if (description != null) {
            Text(description, color = SleepGuardTheme.palette.textTertiary, fontSize = 13.sp)
        }
    }
}

/**
 * A title and a text [value] on its right, in [valueColor]. The value moves under the title, rather
 * than break the title's words, when both don't fit on one line (large text, a narrow screen).
 */
@Composable
internal fun SettingsValueRow(title: String, value: String, valueColor: Color, modifier: Modifier = Modifier) {
    FlowRow(
        modifier.fillMaxWidth().heightIn(min = RowHeight).padding(vertical = Spacing.s),
        horizontalArrangement = Arrangement.spacedBy(Spacing.m),
        itemVerticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, color = SleepGuardTheme.palette.textPrimary, fontSize = 16.sp, modifier = Modifier.weight(1f))
        Text(value, color = valueColor, fontSize = 16.sp)
    }
}

/** A row that opens another screen, with a chevron (decorative: the row is the button). */
@Composable
internal fun SettingsLinkRow(title: String, onClick: () -> Unit) {
    SettingsRow(title, Modifier.clickable(role = Role.Button, onClick = onClick)) {
        Icon(painterResource(R.drawable.ic_settings_chevron), null, tint = SleepGuardTheme.palette.textTertiary)
    }
}

/** A switch row; the whole row toggles. */
@Composable
internal fun SettingsToggleRow(
    title: String,
    checked: Boolean,
    onChange: (Boolean) -> Unit,
    description: String? = null
) {
    val palette = SleepGuardTheme.palette
    SettingsRow(
        title = title,
        description = description,
        modifier = Modifier.toggleable(value = checked, role = Role.Switch, onValueChange = onChange)
    ) {
        Switch(
            checked = checked,
            onCheckedChange = null,
            colors = SwitchDefaults.colors(
                checkedTrackColor = palette.accent,
                checkedThumbColor = palette.textPrimary,
                uncheckedTrackColor = palette.bgElevated,
                uncheckedThumbColor = palette.textTertiary,
                uncheckedBorderColor = palette.border
            )
        )
    }
}

/** A value from a short list, chosen in a menu that opens from the row. */
@Composable
internal fun SettingsChoiceRow(
    title: String,
    options: List<Int>,
    selected: Int,
    label: @Composable (Int) -> String,
    onSelect: (Int) -> Unit
) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    val selectedLabel = label(selected)
    Box {
        SettingsValueRow(
            title = title,
            value = selectedLabel,
            valueColor = SleepGuardTheme.palette.accent,
            modifier = Modifier
                .clickable(role = Role.DropdownList) { expanded = true }
                .semantics { stateDescription = selectedLabel }
        )
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            options.forEach { option ->
                DropdownMenuItem(text = { Text(label(option)) }, onClick = {
                    expanded = false
                    onSelect(option)
                })
            }
        }
    }
}
