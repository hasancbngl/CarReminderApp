package com.hasancbngl.carreminderapp.core.designsystem.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.hasancbngl.carreminderapp.core.designsystem.icon.TrackedItemKind

/**
 * A tracked item row in car detail. The status chip shows only for due-soon and overdue rows.
 * [actionText] is “Done”, or “Paid” for MTV. Group rows in an [AppCard] separated by [AppDivider].
 */
@Composable
fun TrackedItemRow(
    kind: TrackedItemKind,
    status: ItemStatus,
    title: String,
    subtitle: String,
    actionText: String,
    onActionClick: () -> Unit,
    modifier: Modifier = Modifier,
    chipText: String? = null,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 60.dp)
            .padding(start = 16.dp, top = 12.dp, end = 12.dp, bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        StatusIcon(kind = kind, status = status)
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = rowTitleStyle(), color = MaterialTheme.colorScheme.onSurface)
            Text(text = subtitle, style = rowSubtitleStyle(), color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        if (status != ItemStatus.Ok && chipText != null) {
            StatusChip(text = chipText, status = status)
        }
        AppButton(text = actionText, onClick = onActionClick, variant = AppButtonVariant.Text)
    }
}

@Composable
private fun RowsInCard(darkTheme: Boolean) = PreviewContainer(darkTheme = darkTheme) {
    AppCard {
        TrackedItemRow(TrackedItemKind.Insurance, ItemStatus.Ok, "Insurance", "14 Mar 2027 · 83 days", "Done", onActionClick = {})
        AppDivider()
        TrackedItemRow(TrackedItemKind.Kasko, ItemStatus.DueSoon, "Kasko", "2 Jan 2027", "Done", onActionClick = {}, chipText = "12 days")
        AppDivider()
        TrackedItemRow(TrackedItemKind.Inspection, ItemStatus.Overdue, "Vehicle inspection", "Was due 16 Dec 2026", "Done", onActionClick = {}, chipText = "5 days overdue")
        AppDivider()
        TrackedItemRow(TrackedItemKind.Mtv, ItemStatus.Ok, "MTV (January)", "31 Jan 2027 · 41 days", "Paid", onActionClick = {})
    }
}

@Preview(name = "Grouped in a card", widthDp = 360) @Composable
private fun RowsPreview() = RowsInCard(darkTheme = false)

@Preview(name = "Grouped in a card · dark", widthDp = 360) @Composable
private fun RowsDarkPreview() = RowsInCard(darkTheme = true)

@Preview(name = "Overdue · narrow", widthDp = 320) @Composable
private fun RowOverdueNarrowPreview() = PreviewContainer {
    AppCard {
        TrackedItemRow(TrackedItemKind.Inspection, ItemStatus.Overdue, "Vehicle inspection", "Was due 16 Dec 2026", "Done", onActionClick = {}, chipText = "5 days overdue")
    }
}

@Preview(name = "Font scale 2x", widthDp = 360) @Composable
private fun RowFontScalePreview() = PreviewContainer(fontScale = 2f) {
    AppCard {
        TrackedItemRow(TrackedItemKind.Inspection, ItemStatus.Overdue, "Vehicle inspection", "Was due 16 Dec 2026", "Done", onActionClick = {}, chipText = "5 days overdue")
    }
}
