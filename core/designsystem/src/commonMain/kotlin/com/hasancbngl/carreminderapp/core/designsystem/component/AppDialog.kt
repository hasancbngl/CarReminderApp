package com.hasancbngl.carreminderapp.core.designsystem.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hasancbngl.carreminderapp.core.designsystem.icon.AppIcons
import com.hasancbngl.carreminderapp.core.designsystem.theme.AppTheme

/**
 * Dialog for destructive confirmations and the notification rationale. When [destructive],
 * the icon and confirm button use the error colour. Both actions are text buttons.
 */
@Composable
fun AppAlertDialog(
    icon: ImageVector,
    title: String,
    text: String,
    confirmText: String,
    onConfirm: () -> Unit,
    dismissText: String,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    destructive: Boolean = false,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            AppButton(
                text = confirmText,
                onClick = onConfirm,
                variant = if (destructive) AppButtonVariant.DangerText else AppButtonVariant.Text,
            )
        },
        modifier = modifier.widthIn(max = 312.dp),
        dismissButton = { AppButton(text = dismissText, onClick = onDismiss, variant = AppButtonVariant.Text) },
        icon = { Icon(icon, contentDescription = null) },
        title = { Text(text = title, textAlign = TextAlign.Center) },
        text = { Text(text = text, style = dialogBodyStyle()) },
        shape = AppTheme.shapes.xxl,
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        iconContentColor = if (destructive) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
        titleContentColor = MaterialTheme.colorScheme.onSurface,
        textContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
        tonalElevation = 0.dp,
    )
}

@Composable
private fun dialogBodyStyle() = MaterialTheme.typography.bodyMedium.copy(letterSpacing = 0.sp)

// Previews draw the dialog body statically: AlertDialog is a window and doesn't show in previews.

@Composable
private fun DialogSample(
    darkTheme: Boolean,
    icon: ImageVector,
    title: String,
    text: String,
    confirm: String,
    dismiss: String,
    destructive: Boolean,
) {
    PreviewContainer(darkTheme = darkTheme) {
        Surface(
            modifier = Modifier.widthIn(max = 312.dp),
            shape = AppTheme.shapes.xxl,
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            shadowElevation = AppTheme.elevation.level3,
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Icon(icon, null, tint = if (destructive) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary)
                Text(title, style = MaterialTheme.typography.headlineSmall, textAlign = TextAlign.Center)
                Text(text, style = dialogBodyStyle(), color = MaterialTheme.colorScheme.onSurfaceVariant)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End)) {
                    AppButton(dismiss, onClick = {}, variant = AppButtonVariant.Text)
                    AppButton(confirm, onClick = {}, variant = if (destructive) AppButtonVariant.DangerText else AppButtonVariant.Text)
                }
            }
        }
    }
}

@Preview(name = "Destructive confirm") @Composable
private fun DestructiveDialogPreview() = DialogSample(
    darkTheme = false,
    icon = AppIcons.Trash,
    title = "Delete this car?",
    text = "34 ABC 123 and all its history will be removed from this phone. This can't be undone.",
    confirm = "Delete",
    dismiss = "Cancel",
    destructive = true,
)

@Preview(name = "Notification rationale") @Composable
private fun RationaleDialogPreview() = DialogSample(
    darkTheme = false,
    icon = AppIcons.Bell,
    title = "Get reminders?",
    text = "We'll remind you 14, 7 and 3 days before each due date, at 10:00. Nothing leaves your phone.",
    confirm = "Continue",
    dismiss = "Not now",
    destructive = false,
)

@Preview(name = "Destructive confirm · dark") @Composable
private fun DestructiveDialogDarkPreview() = DialogSample(
    darkTheme = true,
    icon = AppIcons.Trash,
    title = "Delete this car?",
    text = "34 ABC 123 and all its history will be removed from this phone. This can't be undone.",
    confirm = "Delete",
    dismiss = "Cancel",
    destructive = true,
)
