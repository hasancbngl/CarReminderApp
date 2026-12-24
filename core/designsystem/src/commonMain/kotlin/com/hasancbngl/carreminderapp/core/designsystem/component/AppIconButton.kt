package com.hasancbngl.carreminderapp.core.designsystem.component

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.hasancbngl.carreminderapp.core.designsystem.icon.AppIcons

/** Icon button styles from Components · Icon buttons. */
enum class AppIconButtonStyle {
    /** App bar actions: onSurfaceVariant, 24 dp icon. */
    Standard,

    /** Back / close in app bars: onSurface, 24 dp icon. */
    Navigation,

    /** 40 dp secondaryContainer circle, 20 dp icon. */
    Tonal,

    /** 40 dp primary circle, 20 dp icon. */
    Filled,
}

/** 48 dp touch target. [contentDescription] is required, e.g. “Settings”, “Back”, “Edit car”. */
@Composable
fun AppIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: AppIconButtonStyle = AppIconButtonStyle.Standard,
    enabled: Boolean = true,
) {
    when (style) {
        AppIconButtonStyle.Standard, AppIconButtonStyle.Navigation -> IconButton(
            onClick = onClick,
            modifier = modifier,
            enabled = enabled,
            colors = IconButtonDefaults.iconButtonColors(
                contentColor = if (style == AppIconButtonStyle.Navigation) {
                    MaterialTheme.colorScheme.onSurface
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
            ),
        ) {
            Icon(imageVector = icon, contentDescription = contentDescription)
        }
        AppIconButtonStyle.Tonal -> FilledTonalIconButton(
            onClick = onClick,
            modifier = modifier,
            enabled = enabled,
        ) {
            Icon(imageVector = icon, contentDescription = contentDescription, modifier = Modifier.size(20.dp))
        }
        AppIconButtonStyle.Filled -> FilledIconButton(
            onClick = onClick,
            modifier = modifier,
            enabled = enabled,
        ) {
            Icon(imageVector = icon, contentDescription = contentDescription, modifier = Modifier.size(20.dp))
        }
    }
}

@Composable
private fun IconButtonStates(darkTheme: Boolean) {
    PreviewContainer(darkTheme = darkTheme) {
        Row {
            AppIconButton(AppIcons.Gear, "Settings", onClick = {})
            AppIconButton(AppIcons.Gear, "Settings", onClick = {}, enabled = false)
            AppIconButton(AppIcons.ArrowBack, "Back", onClick = {}, style = AppIconButtonStyle.Navigation)
            AppIconButton(AppIcons.More, "More options", onClick = {})
        }
        Row {
            AppIconButton(AppIcons.Edit, "Edit car", onClick = {}, style = AppIconButtonStyle.Tonal)
            AppIconButton(AppIcons.Edit, "Edit car", onClick = {}, style = AppIconButtonStyle.Tonal, enabled = false)
            AppIconButton(AppIcons.Plus, "Add", onClick = {}, style = AppIconButtonStyle.Filled)
        }
    }
}

@Preview(name = "Icon buttons") @Composable
private fun IconButtonsPreview() = IconButtonStates(darkTheme = false)

@Preview(name = "Icon buttons · dark") @Composable
private fun IconButtonsDarkPreview() = IconButtonStates(darkTheme = true)
