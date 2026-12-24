package com.hasancbngl.carreminderapp.core.designsystem.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hasancbngl.carreminderapp.core.designsystem.icon.AppIcons
import com.hasancbngl.carreminderapp.core.designsystem.icon.TrackedItemKind

/**
 * One history record: type, “date · km” meta, optional note and an edit button that opens the edit sheet.
 * [editContentDescription] e.g. “Edit Oil change record”.
 */
@Composable
fun HistoryItem(
    kind: TrackedItemKind,
    title: String,
    meta: String,
    editContentDescription: String,
    onEditClick: () -> Unit,
    modifier: Modifier = Modifier,
    note: String? = null,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = 16.dp, top = 14.dp, end = 8.dp, bottom = 14.dp),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        StatusIcon(kind = kind, status = ItemStatus.Ok)
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(text = title, style = rowTitleStyle(), color = MaterialTheme.colorScheme.onSurface)
            Text(text = meta, style = rowSubtitleStyle(), color = MaterialTheme.colorScheme.onSurfaceVariant)
            if (note != null) {
                Text(
                    text = note,
                    style = MaterialTheme.typography.bodyMedium.copy(letterSpacing = 0.sp),
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(top = 2.dp),
                )
            }
        }
        // Standard icon button with the 20 dp icon the design uses here (`.hist .icon-btn .ic-20`).
        IconButton(
            onClick = onEditClick,
            colors = IconButtonDefaults.iconButtonColors(contentColor = MaterialTheme.colorScheme.onSurfaceVariant),
        ) {
            Icon(AppIcons.Edit, contentDescription = editContentDescription, modifier = Modifier.size(20.dp))
        }
    }
}

@Composable
private fun HistorySample(darkTheme: Boolean) = PreviewContainer(darkTheme = darkTheme) {
    AppCard {
        HistoryMonthHeader("December 2026", insideCard = true)
        HistoryItem(
            TrackedItemKind.Oil, "Oil change", "18 Dec 2026 · 84,000 km", "Edit Oil change record", onEditClick = {},
            note = "Shell Helix 5W-30 at Usta Garage, 2,450 TL",
        )
        AppDivider()
        HistoryItem(TrackedItemKind.Mtv, "MTV (July)", "28 Jul 2026", "Edit MTV (July) record", onEditClick = {})
        AppDivider()
        HistoryMonthHeader("March 2026", insideCard = true)
        HistoryItem(TrackedItemKind.Insurance, "Insurance", "10 Mar 2026", "Edit Insurance record", onEditClick = {}, note = "Allianz, 8,900 TL")
    }
}

@Preview(name = "Grouped by month", widthDp = 360) @Composable
private fun HistoryPreview() = HistorySample(darkTheme = false)

@Preview(name = "Grouped by month · dark", widthDp = 360) @Composable
private fun HistoryDarkPreview() = HistorySample(darkTheme = true)

@Preview(name = "Long note wraps", widthDp = 320) @Composable
private fun HistoryLongNotePreview() = PreviewContainer {
    HistoryItem(
        TrackedItemKind.Oil, "Oil change", "18 Dec 2026 · 84,000 km", "Edit Oil change record", onEditClick = {},
        note = "Shell Helix 5W-30 at Usta Garage, oil filter and air filter replaced, cabin filter next time, 2,450 TL",
    )
}

@Preview(name = "Font scale 2x", widthDp = 360) @Composable
private fun HistoryFontScalePreview() = PreviewContainer(fontScale = 2f) {
    HistoryItem(
        TrackedItemKind.Oil, "Oil change", "18 Dec 2026 · 84,000 km", "Edit Oil change record", onEditClick = {},
        note = "Shell Helix 5W-30 at Usta Garage, 2,450 TL",
    )
}
