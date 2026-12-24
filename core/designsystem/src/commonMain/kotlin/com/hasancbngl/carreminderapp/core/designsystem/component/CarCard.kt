package com.hasancbngl.carreminderapp.core.designsystem.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hasancbngl.carreminderapp.core.designsystem.icon.AppIcons
import com.hasancbngl.carreminderapp.core.designsystem.icon.TrackedItemKind

/**
 * One card per car on the car list: plate, name, and the most urgent item with its status.
 * The whole card is tappable. [nudgeText] (“Km last updated 20 days ago”) shows when the last km entry is stale.
 */
@Composable
fun CarCard(
    plate: String,
    name: String,
    urgentKind: TrackedItemKind,
    urgentStatus: ItemStatus,
    urgentTitle: String,
    urgentSubtitle: String,
    chipText: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    nudgeText: String? = null,
) {
    AppCard(modifier = modifier, onClick = onClick) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                PlateTag(plate = plate)
                Text(
                    text = name,
                    style = MaterialTheme.typography.titleMedium.copy(letterSpacing = 0.sp),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
            }
            Column {
                AppDivider()
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    StatusIcon(kind = urgentKind, status = urgentStatus)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = urgentTitle, style = rowTitleStyle())
                        Text(
                            text = urgentSubtitle,
                            style = rowSubtitleStyle(),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    StatusChip(text = chipText, status = urgentStatus)
                }
            }
            if (nudgeText != null) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        AppIcons.Gauge,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(text = nudgeText, style = rowSubtitleStyle(), color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Preview(name = "OK", widthDp = 360) @Composable
private fun CarCardOkPreview() = PreviewContainer {
    CarCard("35 RTY 77", "Toyota Corolla 2023", TrackedItemKind.Insurance, ItemStatus.Ok, "Insurance", "Ends 23 Feb 2027", "64 days", onClick = {})
}

@Preview(name = "Due soon", widthDp = 360) @Composable
private fun CarCardSoonPreview() = PreviewContainer {
    CarCard("34 ABC 123", "Fiat Egea 2021", TrackedItemKind.Oil, ItemStatus.DueSoon, "Oil change", "~2 Jan · 9,400 / 10,000 km", "12 days", onClick = {})
}

@Preview(name = "Overdue", widthDp = 360) @Composable
private fun CarCardOverduePreview() = PreviewContainer {
    CarCard("06 KLM 482", "Renault Clio 2019", TrackedItemKind.Inspection, ItemStatus.Overdue, "Vehicle inspection", "Was due 16 Dec 2026", "5 days overdue", onClick = {})
}

@Preview(name = "Due today", widthDp = 360) @Composable
private fun CarCardTodayPreview() = PreviewContainer {
    CarCard("16 BRS 901", "VW Golf 2018", TrackedItemKind.Mtv, ItemStatus.DueSoon, "MTV (January)", "31 Jan 2027", "Today", onClick = {})
}

@Preview(name = "With km nudge", widthDp = 360) @Composable
private fun CarCardNudgePreview() = PreviewContainer {
    CarCard(
        "34 ABC 123", "Fiat Egea 2021", TrackedItemKind.Insurance, ItemStatus.Ok, "Insurance", "Ends 14 Mar 2027", "83 days",
        onClick = {}, nudgeText = "Km last updated 20 days ago",
    )
}

@Preview(name = "Long name truncates", widthDp = 320) @Composable
private fun CarCardLongNamePreview() = PreviewContainer {
    CarCard("07 ANT 2024", "Mercedes-Benz C 200 d AMG Line 2022", TrackedItemKind.Kasko, ItemStatus.Ok, "Kasko", "Ends 2 May 2027", "132 days", onClick = {})
}

@Preview(name = "Overdue · dark", widthDp = 360) @Composable
private fun CarCardDarkPreview() = PreviewContainer(darkTheme = true) {
    CarCard(
        "06 KLM 482", "Renault Clio 2019", TrackedItemKind.Inspection, ItemStatus.Overdue, "Vehicle inspection", "Was due 16 Dec 2026", "5 days overdue",
        onClick = {}, nudgeText = "Km last updated 20 days ago",
    )
}

@Preview(name = "Font scale 2x", widthDp = 360) @Composable
private fun CarCardFontScalePreview() = PreviewContainer(fontScale = 2f) {
    CarCard(
        "34 ABC 123", "Fiat Egea 2021", TrackedItemKind.Oil, ItemStatus.DueSoon, "Oil change", "~2 Jan · 9,400 / 10,000 km", "12 days",
        onClick = {}, nudgeText = "Km last updated 20 days ago",
    )
}
