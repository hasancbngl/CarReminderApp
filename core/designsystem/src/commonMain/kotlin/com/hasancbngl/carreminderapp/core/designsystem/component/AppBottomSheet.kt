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
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import com.hasancbngl.carreminderapp.core.designsystem.icon.AppIcons
import com.hasancbngl.carreminderapp.core.designsystem.icon.TrackedItemKind
import kotlinx.datetime.LocalDate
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

/** Sheet title row with the 40 dp tonal km circle (“Update km” · “34 ABC 123 · Fiat Egea 2021”). */
@Composable
fun AppSheetHeader(
    icon: ImageVector,
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
) {
    SheetHeaderRow(title = title, subtitle = subtitle, modifier = modifier) {
        TonalCircleIcon(
            icon = icon,
            containerColor = MaterialTheme.colorScheme.secondaryContainer,
            contentColor = MaterialTheme.colorScheme.primary,
            size = StatusIconSize.Large,
        )
    }
}

/**
 * Sheet title row with the tracked item's 40 dp status circle: Mark done (item status)
 * and Edit record ([ItemStatus.Ok]).
 */
@Composable
fun AppSheetHeader(
    kind: TrackedItemKind,
    status: ItemStatus,
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
) {
    SheetHeaderRow(title = title, subtitle = subtitle, modifier = modifier) {
        StatusIcon(kind = kind, status = status, size = StatusIconSize.Large)
    }
}

@Composable
private fun SheetHeaderRow(
    title: String,
    subtitle: String?,
    modifier: Modifier,
    leading: @Composable () -> Unit,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        leading()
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

/**
 * End-aligned sheet actions, 8 dp apart, with the 32 dp bottom padding.
 * [leading] sits at the start (Edit record's “Delete”), pushing the rest to the end.
 */
@Composable
fun AppSheetActions(
    modifier: Modifier = Modifier,
    leading: (@Composable () -> Unit)? = null,
    content: @Composable RowScope.() -> Unit,
) {
    Row(
        modifier = modifier.fillMaxWidth().padding(bottom = 32.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        leading?.invoke()
        Row(
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
            content = content,
        )
    }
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

@Composable
private fun SheetSurface(darkTheme: Boolean, content: @Composable ColumnScope.() -> Unit) {
    AppTheme(darkTheme = darkTheme) {
        Surface(
            color = MaterialTheme.colorScheme.surfaceContainerLowest,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                SheetDragHandle()
                SheetBody(content)
            }
        }
    }
}

@Composable
private fun MarkDoneSample(darkTheme: Boolean) = SheetSurface(darkTheme) {
    AppSheetHeader(TrackedItemKind.Oil, ItemStatus.DueSoon, title = "Mark oil change done", subtitle = "34 ABC 123 · Fiat Egea 2021")
    AppDatePickerField(
        label = "Done date",
        date = LocalDate(2026, 12, 21),
        dateText = "21 Dec 2026",
        pickerStartDate = LocalDate(2026, 12, 21),
        onDateChange = {},
    )
    AppTextField(
        rememberTextFieldState("93,400"),
        label = "Km at oil change",
        suffix = "km",
        keyboardType = KeyboardType.Number,
        helperText = "Defaults to your current km",
    )
    AppTextField(rememberTextFieldState(), label = "Note (optional)", placeholder = "Garage, oil brand, cost…", multiline = true)
    AppInfoBox(
        text = buildAnnotatedString {
            append("Next oil change at ")
            withStyle(InfoBoxEmphasis) { append("103,400 km") }
            append(" or by ")
            withStyle(InfoBoxEmphasis) { append("21 Dec 2027") }
            append(", whichever comes first.")
        },
    )
    AppSheetActions {
        AppButton("Cancel", onClick = {}, variant = AppButtonVariant.Text)
        AppButton("Save", onClick = {})
    }
}

@Preview(name = "Mark done sheet", widthDp = 360) @Composable
private fun MarkDonePreview() = MarkDoneSample(darkTheme = false)

@Preview(name = "Mark done sheet · dark", widthDp = 360) @Composable
private fun MarkDoneDarkPreview() = MarkDoneSample(darkTheme = true)

@Preview(name = "Edit record sheet · leading delete", widthDp = 360) @Composable
private fun EditRecordPreview() = SheetSurface(darkTheme = false) {
    AppSheetHeader(TrackedItemKind.Insurance, ItemStatus.Ok, title = "Edit record", subtitle = "Insurance · 34 ABC 123")
    AppDatePickerField(
        label = "Date",
        date = LocalDate(2026, 3, 10),
        dateText = "10 Mar 2026",
        pickerStartDate = LocalDate(2026, 12, 21),
        onDateChange = {},
    )
    AppTextField(rememberTextFieldState(), label = "Km (optional)", suffix = "km", keyboardType = KeyboardType.Number)
    AppTextField(rememberTextFieldState("Allianz, 8,900 TL"), label = "Note (optional)", multiline = true)
    AppSupportingText("Editing or deleting a record doesn't change due dates. To fix a due date, edit the car.")
    AppSheetActions(
        leading = { AppButton("Delete", onClick = {}, variant = AppButtonVariant.DangerText, leadingIcon = AppIcons.Trash) },
    ) {
        AppButton("Cancel", onClick = {}, variant = AppButtonVariant.Text)
        AppButton("Save", onClick = {})
    }
}

@Preview(name = "Km update sheet", widthDp = 360) @Composable
private fun KmSheetPreview() = KmSheetSample(darkTheme = false, error = false)

@Preview(name = "Km update sheet · error", widthDp = 360) @Composable
private fun KmSheetErrorPreview() = KmSheetSample(darkTheme = false, error = true)

@Preview(name = "Km update sheet · dark", widthDp = 360) @Composable
private fun KmSheetDarkPreview() = KmSheetSample(darkTheme = true, error = false)
