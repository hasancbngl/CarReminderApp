package com.hasancbngl.carreminderapp.core.designsystem.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** 52 × 32 switch. Pass `onCheckedChange = null` when a parent row handles the toggle. */
@Composable
fun AppSwitch(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    Switch(
        checked = checked,
        onCheckedChange = onCheckedChange,
        modifier = modifier,
        enabled = enabled,
        colors = SwitchDefaults.colors(
            checkedTrackColor = MaterialTheme.colorScheme.primary,
            checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
            checkedBorderColor = MaterialTheme.colorScheme.primary,
            uncheckedTrackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
            uncheckedThumbColor = MaterialTheme.colorScheme.outline,
            uncheckedBorderColor = MaterialTheme.colorScheme.outline,
        ),
    )
}

/** Title + optional subtitle with a trailing switch; the whole row toggles (“Track MTV”, “I have kasko”). */
@Composable
fun AppToggleRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    enabled: Boolean = true,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .toggleable(value = checked, enabled = enabled, role = Role.Switch, onValueChange = onCheckedChange),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.bodyLarge.copy(letterSpacing = 0.sp), color = MaterialTheme.colorScheme.onSurface)
            if (subtitle != null) {
                Text(text = subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        AppSwitch(checked = checked, onCheckedChange = null, enabled = enabled)
    }
}

@Composable
private fun SwitchStates(darkTheme: Boolean) {
    PreviewContainer(darkTheme = darkTheme) {
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            AppSwitch(checked = false, onCheckedChange = {})
            AppSwitch(checked = true, onCheckedChange = {})
            AppSwitch(checked = false, onCheckedChange = {}, enabled = false)
            AppSwitch(checked = true, onCheckedChange = {}, enabled = false)
        }
    }
}

@Preview(name = "Switch states") @Composable
private fun SwitchPreview() = SwitchStates(darkTheme = false)

@Preview(name = "Switch states · dark") @Composable
private fun SwitchDarkPreview() = SwitchStates(darkTheme = true)

@Preview(name = "Toggle row · on", widthDp = 360) @Composable
private fun ToggleRowOnPreview() = PreviewContainer {
    AppToggleRow("Track MTV", checked = true, onCheckedChange = {}, subtitle = "Two payments: 31 January and 31 July")
}

@Preview(name = "Toggle row · off, no subtitle", widthDp = 360) @Composable
private fun ToggleRowOffPreview() = PreviewContainer {
    AppToggleRow("I have kasko", checked = false, onCheckedChange = {})
}
