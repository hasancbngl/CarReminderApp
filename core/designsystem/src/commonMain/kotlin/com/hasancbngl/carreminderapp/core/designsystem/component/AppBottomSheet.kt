package com.hasancbngl.carreminderapp.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hasancbngl.carreminderapp.core.designsystem.icon.AppIcons
import com.hasancbngl.carreminderapp.core.designsystem.theme.AppTheme

/**
 * Modal bottom sheet for quick edits (Mark done, Km update, Edit record). Closes on swipe down,
 * scrim tap or the caller's Cancel. Content is laid out with 20 dp sides and 16 dp gaps; end with [AppSheetActions].
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppModalBottomSheet(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    sheetState: SheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    content: @Composable ColumnScope.() -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        modifier = modifier,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
        contentColor = MaterialTheme.colorScheme.onSurface,
        tonalElevation = 0.dp,
        scrimColor = MaterialTheme.colorScheme.scrim,
        dragHandle = { SheetDragHandle() },
    ) {
        SheetBody(content)
    }
}

@Composable
private fun SheetBody(content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(top = 16.dp, start = 20.dp, end = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        content = content,
    )
}

@Composable
private fun SheetDragHandle() {
    Box(modifier = Modifier.height(22.dp), contentAlignment = Alignment.BottomCenter) {
        Box(
            Modifier
                .size(width = 32.dp, height = 4.dp)
                .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.6f), RoundedCornerShape(2.dp)),
        )
    }
}

/** Sheet title row: 40 dp tonal icon circle, title and subtitle (“Update km” · “34 ABC 123 · Fiat Egea 2021”). */
@Composable
fun AppSheetHeader(
    icon: ImageVector,
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        TonalCircleIcon(
            icon = icon,
            containerColor = MaterialTheme.colorScheme.secondaryContainer,
            contentColor = MaterialTheme.colorScheme.primary,
            size = StatusIconSize.Large,
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.titleLarge)
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall.copy(letterSpacing = 0.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

/** End-aligned sheet actions, 8 dp apart, with the 32 dp bottom padding. */
@Composable
fun AppSheetActions(
    modifier: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit,
) {
    Row(
        modifier = modifier.fillMaxWidth().padding(bottom = 32.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
        content = content,
    )
}

// Previews render the sheet's content statically: a ModalBottomSheet is a popup and doesn't show in previews.

@Composable
private fun KmSheetSample(darkTheme: Boolean, error: Boolean) {
    AppTheme(darkTheme = darkTheme) {
        Surface(
            color = MaterialTheme.colorScheme.surfaceContainerLowest,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                SheetDragHandle()
                SheetBody {
                    AppSheetHeader(icon = AppIcons.Gauge, title = "Update km", subtitle = "34 ABC 123 · Fiat Egea 2021")
                    AppTextField(
                        state = rememberTextFieldState(if (error) "92,000" else "94,050"),
                        label = "Current km",
                        suffix = "km",
                        keyboardType = KeyboardType.Number,
                        helperText = "Last entry: 93,400 km on 18 Dec 2026",
                        errorText = if (error) "Can't be lower than your last entry (93,400 km)" else null,
                    )
                    AppSheetActions {
                        AppButton("Cancel", onClick = {}, variant = AppButtonVariant.Text)
                        AppButton("Save", onClick = {}, enabled = !error)
                    }
                }
            }
        }
    }
}

@Preview(name = "Km update sheet", widthDp = 360) @Composable
private fun KmSheetPreview() = KmSheetSample(darkTheme = false, error = false)

@Preview(name = "Km update sheet · error", widthDp = 360) @Composable
private fun KmSheetErrorPreview() = KmSheetSample(darkTheme = false, error = true)

@Preview(name = "Km update sheet · dark", widthDp = 360) @Composable
private fun KmSheetDarkPreview() = KmSheetSample(darkTheme = true, error = false)
