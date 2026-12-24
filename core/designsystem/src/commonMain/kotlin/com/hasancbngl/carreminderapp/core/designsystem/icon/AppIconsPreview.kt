package com.hasancbngl.carreminderapp.core.designsystem.icon

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.hasancbngl.carreminderapp.core.designsystem.component.ItemStatus
import com.hasancbngl.carreminderapp.core.designsystem.component.StatusIcon
import com.hasancbngl.carreminderapp.core.designsystem.component.StatusIconSize
import com.hasancbngl.carreminderapp.core.designsystem.theme.AppTheme

/** Every icon with its name, like the design's icon grid. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun IconGallery() {
    FlowRow(
        modifier = Modifier
            .background(MaterialTheme.colorScheme.surface)
            .padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        AppIcons.all.forEach { icon ->
            Column(
                modifier = Modifier.width(72.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Icon(imageVector = icon, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(
                    text = icon.name.removePrefix("AppIcons."),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

@Preview(name = "Icons · light", widthDp = 360) @Composable
private fun AppIconsLightPreview() = AppTheme(darkTheme = false) { IconGallery() }

@Preview(name = "Icons · dark", widthDp = 360) @Composable
private fun AppIconsDarkPreview() = AppTheme(darkTheme = true) { IconGallery() }

/** The sizes the design uses: 18 (buttons, chips), 20 (rows, fields), 24 (app bars), 44 (empty art). */
@Preview(name = "Icon sizes")
@Composable
private fun AppIconSizesPreview() = AppTheme {
    Row(
        modifier = Modifier.background(MaterialTheme.colorScheme.surface).padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        listOf(18, 20, 24).forEach { size ->
            Icon(AppIcons.Car, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(size.dp))
        }
        Icon(AppIcons.Car.withStroke(1.5f), null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(44.dp))
    }
}

/** Each tracked item's icon in its three status circles. */
@Composable
private fun TrackedItemIcons() {
    Column(
        modifier = Modifier.background(MaterialTheme.colorScheme.surface).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        TrackedItemKind.entries.forEach { kind ->
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                ItemStatus.entries.forEach { status -> StatusIcon(kind, status) }
                StatusIcon(kind, ItemStatus.Ok, size = StatusIconSize.Large)
                Text(kind.name, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
            }
        }
    }
}

@Preview(name = "Tracked item icons") @Composable
private fun TrackedItemIconsPreview() = AppTheme(darkTheme = false) { TrackedItemIcons() }

@Preview(name = "Tracked item icons · dark") @Composable
private fun TrackedItemIconsDarkPreview() = AppTheme(darkTheme = true) { TrackedItemIcons() }
