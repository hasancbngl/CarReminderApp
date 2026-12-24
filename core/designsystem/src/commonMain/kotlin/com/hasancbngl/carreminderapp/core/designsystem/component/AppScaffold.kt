package com.hasancbngl.carreminderapp.core.designsystem.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.hasancbngl.carreminderapp.core.designsystem.icon.AppIcons
import com.hasancbngl.carreminderapp.core.designsystem.icon.TrackedItemKind
import com.hasancbngl.carreminderapp.core.designsystem.theme.AppTheme

/**
 * Screen frame on the app background: app bar slot, optional FAB, and the app snackbar host.
 * Apply the given [PaddingValues] to the content, then the 16 dp screen side padding.
 */
@Composable
fun AppScaffold(
    modifier: Modifier = Modifier,
    topBar: @Composable () -> Unit = {},
    floatingActionButton: @Composable () -> Unit = {},
    snackbarHostState: SnackbarHostState? = null,
    content: @Composable (PaddingValues) -> Unit,
) {
    Scaffold(
        modifier = modifier,
        topBar = topBar,
        floatingActionButton = floatingActionButton,
        snackbarHost = { snackbarHostState?.let { AppSnackbarHost(it) } },
        containerColor = MaterialTheme.colorScheme.background,
        contentColor = MaterialTheme.colorScheme.onBackground,
        content = content,
    )
}

@Composable
private fun CarListSample(darkTheme: Boolean) {
    AppTheme(darkTheme = darkTheme) {
        AppScaffold(
            topBar = {
                AppLargeTitleBar("My cars") { AppIconButton(AppIcons.Gear, "Settings", onClick = {}) }
            },
            floatingActionButton = { AppFab("Add car", AppIcons.Plus, onClick = {}) },
            snackbarHostState = remember { SnackbarHostState() },
        ) { padding ->
            Column(
                modifier = Modifier.padding(padding).padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                AppSupportingText("2 cars · 1 overdue", size = SupportingTextSize.Body)
                CarCard("06 KLM 482", "Renault Clio 2019", TrackedItemKind.Inspection, ItemStatus.Overdue, "Vehicle inspection", "Was due 16 Dec 2026", "5 days overdue", onClick = {})
                CarCard("35 RTY 77", "Toyota Corolla 2023", TrackedItemKind.Insurance, ItemStatus.Ok, "Insurance", "Ends 23 Feb 2027", "64 days", onClick = {})
            }
        }
    }
}

@Preview(name = "Car list screen frame", widthDp = 360, heightDp = 640) @Composable
private fun ScaffoldPreview() = CarListSample(darkTheme = false)

@Preview(name = "Car list screen frame · dark", widthDp = 360, heightDp = 640) @Composable
private fun ScaffoldDarkPreview() = CarListSample(darkTheme = true)
