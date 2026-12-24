package com.hasancbngl.carreminderapp.core.designsystem.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hasancbngl.carreminderapp.core.designsystem.icon.AppIcons

/**
 * Settings row: leading icon, title, subtitle and an optional [trailing] slot
 * ([SettingsChevron], [SettingsValue], a [StatusChip] or a button). Tappable when [onClick] is set.
 */
@Composable
fun SettingsRow(
    icon: ImageVector,
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    onClick: (() -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable(role = Role.Button, onClick = onClick) else Modifier)
            .heightIn(min = 56.dp)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge.copy(letterSpacing = 0.sp),
                color = MaterialTheme.colorScheme.onSurface,
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall.copy(letterSpacing = 0.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        trailing?.invoke()
    }
}

/** 20 dp chevron for rows that navigate. */
@Composable
fun SettingsChevron() {
    Icon(
        AppIcons.Chevron,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.size(20.dp),
    )
}

/** Trailing value text (“10:00”). */
@Composable
fun SettingsValue(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyMedium.copy(letterSpacing = 0.sp),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

@Composable
private fun SettingsSample(darkTheme: Boolean) = PreviewContainer(darkTheme = darkTheme) {
    AppCard {
        SettingsRow(AppIcons.Globe, "Language", subtitle = "Device (English)", onClick = {}) { SettingsChevron() }
        AppDivider()
        SettingsRow(AppIcons.Clock, "Notification time", subtitle = "Reminders fire at this time", onClick = {}) { SettingsValue("10:00") }
        AppDivider()
        SettingsRow(AppIcons.Bell, "Notifications", subtitle = "Off: tap to open system settings") {
            StatusChip("Off", ItemStatus.Overdue)
        }
        AppDivider()
        SettingsRow(AppIcons.Info, "About", subtitle = "Version 1.0.0", onClick = {}) { SettingsChevron() }
    }
}

@Preview(name = "Settings rows", widthDp = 360) @Composable
private fun SettingsPreview() = SettingsSample(darkTheme = false)

@Preview(name = "Settings rows · dark", widthDp = 360) @Composable
private fun SettingsDarkPreview() = SettingsSample(darkTheme = true)

@Preview(name = "Title only, no trailing", widthDp = 360) @Composable
private fun SettingsTitleOnlyPreview() = PreviewContainer {
    AppCard { SettingsRow(AppIcons.Info, "About") }
}
