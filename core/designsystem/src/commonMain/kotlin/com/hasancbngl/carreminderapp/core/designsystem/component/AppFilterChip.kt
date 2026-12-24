package com.hasancbngl.carreminderapp.core.designsystem.component

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.hasancbngl.carreminderapp.core.designsystem.icon.AppIcons
import com.hasancbngl.carreminderapp.core.designsystem.theme.AppTheme

/** Single-select filter chip (History type filter). Selected shows a check on secondaryContainer. */
@Composable
fun AppFilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(text = label, style = MaterialTheme.typography.labelLarge) },
        modifier = modifier,
        enabled = enabled,
        leadingIcon = if (selected) {
            { Icon(AppIcons.Check, contentDescription = null, modifier = Modifier.size(18.dp)) }
        } else {
            null
        },
        shape = AppTheme.shapes.md,
        colors = FilterChipDefaults.filterChipColors(
            labelColor = MaterialTheme.colorScheme.onSurfaceVariant,
            selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
            selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer,
            selectedLeadingIconColor = MaterialTheme.colorScheme.onSecondaryContainer,
        ),
        border = FilterChipDefaults.filterChipBorder(
            enabled = enabled,
            selected = selected,
            borderColor = MaterialTheme.colorScheme.outline,
        ),
    )
}

/** Horizontally scrolling row of filter chips, 8 dp apart. */
@Composable
fun AppFilterChipRow(
    modifier: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit,
) {
    Row(
        modifier = modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        content = content,
    )
}

@Composable
private fun ChipRowSample(darkTheme: Boolean) {
    PreviewContainer(darkTheme = darkTheme) {
        AppFilterChipRow {
            AppFilterChip("All", selected = true, onClick = {})
            AppFilterChip("Insurance", selected = false, onClick = {})
            AppFilterChip("Kasko", selected = false, onClick = {}, enabled = false)
            AppFilterChip("Vehicle inspection", selected = false, onClick = {})
            AppFilterChip("Oil change", selected = false, onClick = {})
            AppFilterChip("MTV", selected = false, onClick = {})
        }
    }
}

@Preview(name = "Chip row · narrow", widthDp = 320) @Composable
private fun ChipRowPreview() = ChipRowSample(darkTheme = false)

@Preview(name = "Chip row · dark", widthDp = 320) @Composable
private fun ChipRowDarkPreview() = ChipRowSample(darkTheme = true)

@Preview(name = "Selected") @Composable
private fun ChipSelectedPreview() = PreviewContainer { AppFilterChip("Insurance", selected = true, onClick = {}) }

@Preview(name = "Unselected") @Composable
private fun ChipUnselectedPreview() = PreviewContainer { AppFilterChip("Insurance", selected = false, onClick = {}) }

@Preview(name = "Disabled") @Composable
private fun ChipDisabledPreview() = PreviewContainer { AppFilterChip("Kasko", selected = false, onClick = {}, enabled = false) }

@Preview(name = "Font scale 2x", widthDp = 360) @Composable
private fun ChipFontScalePreview() = PreviewContainer(fontScale = 2f) {
    AppFilterChipRow {
        AppFilterChip("All", selected = true, onClick = {})
        AppFilterChip("Vehicle inspection", selected = false, onClick = {})
    }
}
