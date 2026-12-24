package com.hasancbngl.carreminderapp.core.designsystem.component

import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.sp
import com.hasancbngl.carreminderapp.core.designsystem.icon.AppIcons
import com.hasancbngl.carreminderapp.core.designsystem.theme.AppTheme

/**
 * The car list's “Add car” FAB. Extended when [expanded]; collapses to icon-only while the
 * list scrolls down (the caller drives [expanded]). [text] doubles as the collapsed content description.
 */
@Composable
fun AppFab(
    text: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    expanded: Boolean = true,
) {
    ExtendedFloatingActionButton(
        text = { Text(text = text, style = MaterialTheme.typography.titleMedium.copy(letterSpacing = 0.sp)) },
        icon = { Icon(imageVector = icon, contentDescription = if (expanded) null else text) },
        onClick = onClick,
        modifier = modifier,
        expanded = expanded,
        shape = AppTheme.shapes.xl,
        containerColor = MaterialTheme.colorScheme.primaryContainer,
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        elevation = FloatingActionButtonDefaults.elevation(
            defaultElevation = AppTheme.elevation.level3,
            pressedElevation = AppTheme.elevation.level2,
            focusedElevation = AppTheme.elevation.level3,
            hoveredElevation = AppTheme.elevation.level3,
        ),
    )
}

@Preview(name = "Extended") @Composable
private fun FabExtendedPreview() = PreviewContainer { AppFab("Add car", AppIcons.Plus, onClick = {}) }

@Preview(name = "Collapsed") @Composable
private fun FabCollapsedPreview() = PreviewContainer { AppFab("Add car", AppIcons.Plus, onClick = {}, expanded = false) }

@Preview(name = "Extended · dark") @Composable
private fun FabDarkPreview() = PreviewContainer(darkTheme = true) { AppFab("Add car", AppIcons.Plus, onClick = {}) }
