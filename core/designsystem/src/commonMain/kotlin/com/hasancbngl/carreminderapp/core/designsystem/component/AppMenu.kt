package com.hasancbngl.carreminderapp.core.designsystem.component

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hasancbngl.carreminderapp.core.designsystem.icon.AppIcons
import com.hasancbngl.carreminderapp.core.designsystem.theme.AppTheme

/** Dropdown menu (min 180 dp, surfaceContainer, 4 dp corners). Fill it with [AppMenuItem]s. */
@Composable
fun AppDropdownMenu(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    DropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismissRequest,
        modifier = modifier.widthIn(min = 180.dp),
        shape = AppTheme.shapes.xs,
        containerColor = MaterialTheme.colorScheme.surfaceContainer,
        tonalElevation = 0.dp,
        shadowElevation = AppTheme.elevation.level2,
        content = content,
    )
}

/** 48 dp menu row with a 20 dp leading icon. [destructive] colours text and icon with error. */
@Composable
fun AppMenuItem(
    text: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    destructive: Boolean = false,
) {
    val content = if (destructive) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
    val iconColor = if (destructive) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
    DropdownMenuItem(
        text = { Text(text = text, style = MaterialTheme.typography.bodyLarge.copy(fontSize = 15.sp, lineHeight = 20.sp, letterSpacing = 0.sp)) },
        onClick = onClick,
        modifier = modifier,
        leadingIcon = { Icon(icon, contentDescription = null, modifier = Modifier.size(20.dp)) },
        colors = MenuDefaults.itemColors(textColor = content, leadingIconColor = iconColor),
    )
}

// Preview draws the menu body statically: DropdownMenu is a popup.

@Composable
private fun MenuSample(darkTheme: Boolean) = PreviewContainer(darkTheme = darkTheme) {
    Surface(
        shape = AppTheme.shapes.xs,
        color = MaterialTheme.colorScheme.surfaceContainer,
        shadowElevation = AppTheme.elevation.level2,
        modifier = Modifier.widthIn(min = 180.dp),
    ) {
        Column(Modifier.padding(vertical = 8.dp)) {
            AppMenuItem("Edit record", AppIcons.Edit, onClick = {})
            AppMenuItem("Delete record", AppIcons.Trash, onClick = {}, destructive = true)
        }
    }
}

@Preview(name = "Menu") @Composable
private fun MenuPreview() = MenuSample(darkTheme = false)

@Preview(name = "Menu · dark") @Composable
private fun MenuDarkPreview() = MenuSample(darkTheme = true)
