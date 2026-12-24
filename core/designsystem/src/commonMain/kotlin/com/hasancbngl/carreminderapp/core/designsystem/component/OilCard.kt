package com.hasancbngl.carreminderapp.core.designsystem.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.hasancbngl.carreminderapp.core.designsystem.icon.TrackedItemKind

/**
 * Oil change card: estimate, km progress, status and Mark done.
 * [fraction] is km driven since the last change divided by the interval (1.0 = 100%).
 * [progressContentDescription] is read for the bar, e.g. “45% of oil interval used”.
 */
@Composable
fun OilCard(
    title: String,
    status: ItemStatus,
    subtitle: String,
    chipText: String,
    fraction: Float,
    progressContentDescription: String,
    kmText: String,
    markDoneText: String,
    onMarkDoneClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tone = when (status) {
        ItemStatus.Ok -> AppCardTone.Outlined
        ItemStatus.DueSoon -> AppCardTone.OutlinedDueSoon
        ItemStatus.Overdue -> AppCardTone.OutlinedOverdue
    }
    AppCard(modifier = modifier, tone = tone) {
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                StatusIcon(kind = TrackedItemKind.Oil, status = status)
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = title, style = MaterialTheme.typography.titleMedium)
                    Text(text = subtitle, style = rowSubtitleStyle(), color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                StatusChip(text = chipText, status = status)
            }
            AppLinearProgress(
                fraction = fraction,
                modifier = Modifier.clearAndSetSemantics { contentDescription = progressContentDescription },
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = kmText,
                    style = rowSubtitleStyle(),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f),
                )
                AppButton(text = markDoneText, onClick = onMarkDoneClick, variant = AppButtonVariant.Outlined, compact = true)
            }
        }
    }
}

@Preview(name = "Estimate · OK", widthDp = 360) @Composable
private fun OilOkPreview() = PreviewContainer {
    OilCard("Oil change", ItemStatus.Ok, "~2 months · around 24 Feb 2027", "65 days", 0.45f, "45% of oil interval used", "4,500 / 10,000 km since last change", "Mark done", onMarkDoneClick = {})
}

@Preview(name = "Estimate · due soon · past 90%", widthDp = 360) @Composable
private fun OilSoonPreview() = PreviewContainer {
    OilCard("Oil change", ItemStatus.DueSoon, "~2 weeks · around 2 Jan 2027", "12 days", 0.94f, "94% of oil interval used", "9,400 / 10,000 km since last change", "Mark done", onMarkDoneClick = {})
}

@Preview(name = "No estimate yet", widthDp = 360) @Composable
private fun OilNoEstimatePreview() = PreviewContainer {
    OilCard("Oil change", ItemStatus.Ok, "Due at 94,000 km or by 1 Sep 2027", "254 days", 0.54f, "54% of oil interval used", "Add another km entry to get a date estimate", "Mark done", onMarkDoneClick = {})
}

@Preview(name = "Overdue · km limit reached", widthDp = 360) @Composable
private fun OilOverduePreview() = PreviewContainer {
    OilCard("Oil change", ItemStatus.Overdue, "Km limit reached on ~15 Dec", "Km limit reached", 1.025f, "100% of oil interval used", "10,250 / 10,000 km since last change", "Mark done", onMarkDoneClick = {})
}

@Preview(name = "Due soon · dark", widthDp = 360) @Composable
private fun OilDarkPreview() = PreviewContainer(darkTheme = true) {
    OilCard("Oil change", ItemStatus.DueSoon, "~2 weeks · around 2 Jan 2027", "12 days", 0.94f, "94% of oil interval used", "9,400 / 10,000 km since last change", "Mark done", onMarkDoneClick = {})
}

@Preview(name = "Font scale 2x", widthDp = 360) @Composable
private fun OilFontScalePreview() = PreviewContainer(fontScale = 2f) {
    OilCard("Oil change", ItemStatus.DueSoon, "~2 weeks · around 2 Jan 2027", "12 days", 0.94f, "94% of oil interval used", "9,400 / 10,000 km since last change", "Mark done", onMarkDoneClick = {})
}
