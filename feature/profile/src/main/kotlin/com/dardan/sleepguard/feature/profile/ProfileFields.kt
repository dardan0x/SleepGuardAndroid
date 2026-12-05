package com.dardan.sleepguard.feature.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dardan.sleepguard.core.designsystem.Radii
import com.dardan.sleepguard.core.designsystem.SleepGuardTheme
import com.dardan.sleepguard.core.designsystem.Spacing

/** A page's title and its fields. */
@Composable
internal fun ProfilePageColumn(title: String, spacing: Int, fields: @Composable () -> Unit) {
    Column(
        Modifier.fillMaxWidth().padding(horizontal = Spacing.l, vertical = Spacing.s),
        verticalArrangement = Arrangement.spacedBy(spacing.dp)
    ) {
        Text(
            title,
            color = SleepGuardTheme.palette.textPrimary,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.semantics { heading() }
        )
        fields()
    }
}

/** The small caps label over a field. */
@Composable
internal fun ProfileFieldTitle(text: String, modifier: Modifier = Modifier) {
    Text(
        text.uppercase(),
        color = SleepGuardTheme.palette.textTertiary,
        fontSize = 13.sp,
        fontWeight = FontWeight.Medium,
        maxLines = 1,
        modifier = modifier
    )
}

/** A labelled text field; [number] brings up the number pad. The label names the field for TalkBack. */
@Composable
internal fun ProfileTextInput(title: String, text: String, onChange: (String) -> Unit, number: Boolean = false) {
    val palette = SleepGuardTheme.palette
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.s)) {
        ProfileFieldTitle(title, Modifier.clearAndSetSemantics {})
        TextField(
            value = text,
            onValueChange = onChange,
            singleLine = true,
            shape = Radii.small,
            keyboardOptions = KeyboardOptions(keyboardType = if (number) KeyboardType.Decimal else KeyboardType.Text),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = palette.bgCard,
                unfocusedContainerColor = palette.bgCard,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
                focusedTextColor = palette.textPrimary,
                unfocusedTextColor = palette.textPrimary
            ),
            modifier = Modifier.fillMaxWidth().semantics { contentDescription = title }
        )
    }
}

/** A labelled row of chips; the chosen one is filled with the accent. */
@Composable
internal fun <T> ProfileChoice(title: String, options: List<Pair<String, T>>, selected: T, onSelect: (T) -> Unit) {
    val palette = SleepGuardTheme.palette
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        ProfileFieldTitle(title)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(Spacing.s)) {
            for ((label, value) in options) {
                val isSelected = value == selected
                Text(
                    label,
                    color = if (isSelected) palette.bgPrimary else palette.textPrimary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .selectable(isSelected, role = Role.RadioButton, onClick = { onSelect(value) })
                        .background(if (isSelected) palette.accent else palette.bgElevated, Radii.small)
                        .padding(horizontal = 14.dp, vertical = Spacing.s)
                )
            }
        }
    }
}
