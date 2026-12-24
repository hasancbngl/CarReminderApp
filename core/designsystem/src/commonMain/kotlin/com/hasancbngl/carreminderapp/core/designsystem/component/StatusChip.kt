package com.hasancbngl.carreminderapp.core.designsystem.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hasancbngl.carreminderapp.core.designsystem.icon.AppIcons
import com.hasancbngl.carreminderapp.core.designsystem.theme.AppTheme
import com.hasancbngl.carreminderapp.core.designsystem.theme.tabularNums

/** Non-interactive status chip: the one place status colour appears. Always carries text (“83 days”, “Today”). */
@Composable
fun StatusChip(
    text: String,
    status: ItemStatus,
    modifier: Modifier = Modifier,
) {
    ChipSurface(
        text = text,
        containerColor = status.containerColor,
        contentColor = status.contentColor,
        border = null,
        showCheck = false,
        modifier = modifier,
    )
}

/** Outlined “done” chip used in history (e.g. “Paid”), with a leading check. */
@Composable
fun DoneChip(
    text: String,
    modifier: Modifier = Modifier,
) {
    ChipSurface(
        text = text,
        containerColor = Color.Transparent,
        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        showCheck = true,
        modifier = modifier,
    )
}

@Composable
private fun ChipSurface(
    text: String,
    containerColor: Color,
    contentColor: Color,
    border: BorderStroke?,
    showCheck: Boolean,
    modifier: Modifier,
) {
    Surface(
        modifier = modifier,
        shape = AppTheme.shapes.md,
        color = containerColor,
        contentColor = contentColor,
        border = border,
    ) {
        Row(
            modifier = Modifier.height(28.dp).padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            if (showCheck) Icon(AppIcons.Check, contentDescription = null, modifier = Modifier.size(16.dp))
            Text(text = text, style = chipTextStyle(), maxLines = 1)
        }
    }
}

@Composable
private fun chipTextStyle(): TextStyle = MaterialTheme.typography.labelLarge
    .copy(fontSize = 13.sp, lineHeight = 16.sp, letterSpacing = 0.sp)
    .tabularNums()

@Composable
private fun AllChips() {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        StatusChip("83 days", ItemStatus.Ok)
        StatusChip("12 days", ItemStatus.DueSoon)
        StatusChip("Today", ItemStatus.DueSoon)
    }
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        StatusChip("5 days overdue", ItemStatus.Overdue)
        StatusChip("Km limit reached", ItemStatus.Overdue)
        DoneChip("Paid")
    }
}

@Preview(name = "Status chips") @Composable
private fun StatusChipsPreview() = PreviewContainer { AllChips() }

@Preview(name = "Status chips · dark") @Composable
private fun StatusChipsDarkPreview() = PreviewContainer(darkTheme = true) { AllChips() }

@Preview(name = "Font scale 2x") @Composable
private fun StatusChipFontScalePreview() = PreviewContainer(fontScale = 2f) {
    StatusChip("5 days overdue", ItemStatus.Overdue)
    DoneChip("Paid")
}
