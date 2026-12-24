package com.hasancbngl.carreminderapp.core.designsystem.component

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hasancbngl.carreminderapp.core.designsystem.icon.AppIcons
import com.hasancbngl.carreminderapp.core.designsystem.theme.AppTheme

/** Large title bar for the car list (“My cars” + settings). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppLargeTitleBar(
    title: String,
    modifier: Modifier = Modifier,
    actions: @Composable RowScope.() -> Unit = {},
) {
    TopAppBar(
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        },
        modifier = modifier,
        actions = actions,
        colors = barColors(),
    )
}

/**
 * Small bar with back navigation, title, optional subtitle and actions (car detail).
 * [titleIsPlate] renders the title in the mono plate style.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppTopAppBar(
    title: String,
    onNavigateBack: () -> Unit,
    backContentDescription: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    titleIsPlate: Boolean = false,
    actions: @Composable RowScope.() -> Unit = {},
) {
    TopAppBar(
        title = { BarTitle(title = title, subtitle = subtitle, titleIsPlate = titleIsPlate) },
        modifier = modifier,
        navigationIcon = {
            AppIconButton(
                icon = AppIcons.ArrowBack,
                contentDescription = backContentDescription,
                onClick = onNavigateBack,
                style = AppIconButtonStyle.Navigation,
            )
        },
        actions = actions,
        colors = barColors(),
    )
}

/** Form bar: close + title + text action (“Add car” … “Save”). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppFormTopBar(
    title: String,
    onClose: () -> Unit,
    closeContentDescription: String,
    actionText: String,
    onAction: () -> Unit,
    modifier: Modifier = Modifier,
    actionEnabled: Boolean = true,
) {
    TopAppBar(
        title = { BarTitle(title = title, subtitle = null, titleIsPlate = false) },
        modifier = modifier,
        navigationIcon = {
            AppIconButton(
                icon = AppIcons.Close,
                contentDescription = closeContentDescription,
                onClick = onClose,
                style = AppIconButtonStyle.Navigation,
            )
        },
        actions = {
            AppButton(
                text = actionText,
                onClick = onAction,
                variant = AppButtonVariant.Text,
                enabled = actionEnabled,
                modifier = Modifier.padding(end = 4.dp),
            )
        },
        colors = barColors(),
    )
}

@Composable
private fun BarTitle(title: String, subtitle: String?, titleIsPlate: Boolean) {
    Column {
        Text(
            text = title,
            style = if (titleIsPlate) {
                AppTheme.typography.plateLarge
            } else {
                MaterialTheme.typography.titleLarge.copy(fontSize = 20.sp, lineHeight = 28.sp)
            },
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        if (subtitle != null) {
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun barColors() = TopAppBarDefaults.topAppBarColors(
    containerColor = MaterialTheme.colorScheme.surface,
    titleContentColor = MaterialTheme.colorScheme.onSurface,
    actionIconContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
)

@Preview(name = "Large title · car list", widthDp = 360) @Composable
private fun LargeTitlePreview() = PreviewContainer {
    AppLargeTitleBar(title = "My cars") {
        AppIconButton(AppIcons.Gear, "Settings", onClick = {})
    }
}

@Preview(name = "Back + plate + subtitle · car detail", widthDp = 360) @Composable
private fun DetailBarPreview() = PreviewContainer {
    AppTopAppBar(
        title = "34 ABC 123",
        subtitle = "Fiat Egea 2021",
        titleIsPlate = true,
        onNavigateBack = {},
        backContentDescription = "Back",
    ) {
        AppIconButton(AppIcons.History, "History", onClick = {})
        AppIconButton(AppIcons.Edit, "Edit car", onClick = {})
    }
}

@Preview(name = "Form · close + save", widthDp = 360) @Composable
private fun FormBarPreview() = PreviewContainer {
    AppFormTopBar(title = "Add car", onClose = {}, closeContentDescription = "Close", actionText = "Save", onAction = {})
}

@Preview(name = "Car detail · dark, long subtitle", widthDp = 320) @Composable
private fun DetailBarDarkPreview() = PreviewContainer(darkTheme = true) {
    AppTopAppBar(
        title = "07 ANT 2024",
        subtitle = "Mercedes-Benz C 200 d AMG Line 2022",
        titleIsPlate = true,
        onNavigateBack = {},
        backContentDescription = "Back",
    ) {
        AppIconButton(AppIcons.History, "History", onClick = {})
        AppIconButton(AppIcons.Edit, "Edit car", onClick = {})
    }
}

@Preview(name = "History · title + subtitle", widthDp = 360) @Composable
private fun HistoryBarPreview() = PreviewContainer {
    AppTopAppBar(title = "History", subtitle = "34 ABC 123 · Fiat Egea 2021", onNavigateBack = {}, backContentDescription = "Back")
}

@Preview(name = "Settings · title only", widthDp = 360) @Composable
private fun SettingsBarPreview() = PreviewContainer {
    AppTopAppBar(title = "Settings", onNavigateBack = {}, backContentDescription = "Back")
}

@Preview(name = "Font scale 2x", widthDp = 360) @Composable
private fun BarFontScalePreview() = PreviewContainer(fontScale = 2f) {
    AppTopAppBar(title = "34 ABC 123", subtitle = "Fiat Egea 2021", titleIsPlate = true, onNavigateBack = {}, backContentDescription = "Back") {
        AppIconButton(AppIcons.History, "History", onClick = {})
        AppIconButton(AppIcons.Edit, "Edit car", onClick = {})
    }
}
