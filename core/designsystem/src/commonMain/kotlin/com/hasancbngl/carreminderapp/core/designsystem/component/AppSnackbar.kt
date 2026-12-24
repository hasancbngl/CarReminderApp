package com.hasancbngl.carreminderapp.core.designsystem.component

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarData
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.sp
import com.hasancbngl.carreminderapp.core.designsystem.theme.AppTheme

/** Host that renders every snackbar in the app style. Put it in the screen's Scaffold. */
@Composable
fun AppSnackbarHost(
    hostState: SnackbarHostState,
    modifier: Modifier = Modifier,
) {
    SnackbarHost(hostState = hostState, modifier = modifier) { data -> AppSnackbar(data) }
}

/** Confirms an action the user just took. At most one action (e.g. “Undo”). */
@Composable
fun AppSnackbar(
    data: SnackbarData,
    modifier: Modifier = Modifier,
) {
    SnackbarContent(
        message = data.visuals.message,
        actionLabel = data.visuals.actionLabel,
        onAction = data::performAction,
        modifier = modifier,
    )
}

@Composable
private fun SnackbarContent(
    message: String,
    actionLabel: String?,
    onAction: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Snackbar(
        modifier = modifier,
        action = actionLabel?.let {
            {
                TextButton(onClick = onAction) {
                    Text(text = it, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.inversePrimary)
                }
            }
        },
        shape = AppTheme.shapes.xs,
        containerColor = MaterialTheme.colorScheme.inverseSurface,
        contentColor = MaterialTheme.colorScheme.inverseOnSurface,
    ) {
        Text(text = message, style = MaterialTheme.typography.bodyMedium.copy(letterSpacing = 0.sp))
    }
}

@Preview(name = "With action", widthDp = 360) @Composable
private fun SnackbarActionPreview() = PreviewContainer {
    SnackbarContent("Insurance marked done. Next due 14 Mar 2028", actionLabel = "Undo", onAction = {})
}

@Preview(name = "Message only", widthDp = 360) @Composable
private fun SnackbarMessagePreview() = PreviewContainer {
    SnackbarContent("Car added", actionLabel = null, onAction = {})
}

@Preview(name = "Dark", widthDp = 360) @Composable
private fun SnackbarDarkPreview() = PreviewContainer(darkTheme = true) {
    SnackbarContent("Record deleted", actionLabel = "Undo", onAction = {})
}
