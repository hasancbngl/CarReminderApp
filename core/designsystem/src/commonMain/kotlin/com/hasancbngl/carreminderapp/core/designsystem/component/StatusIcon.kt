package com.hasancbngl.carreminderapp.core.designsystem.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.hasancbngl.carreminderapp.core.designsystem.icon.TrackedItemKind
import com.hasancbngl.carreminderapp.core.designsystem.icon.icon

/** 36 dp default, 40 dp large (sheet header). */
enum class StatusIconSize(internal val diameter: Dp) { Default(36.dp), Large(40.dp) }

/** Tonal status circle with the tracked item's icon (`.item-ic`). Decorative: the row text carries the meaning. */
@Composable
fun StatusIcon(
    kind: TrackedItemKind,
    status: ItemStatus,
    modifier: Modifier = Modifier,
    size: StatusIconSize = StatusIconSize.Default,
) {
    TonalCircleIcon(
        icon = kind.icon,
        containerColor = status.containerColor,
        contentColor = status.contentColor,
        modifier = modifier,
        size = size,
    )
}

@Composable
internal fun TonalCircleIcon(
    icon: ImageVector,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier,
    size: StatusIconSize = StatusIconSize.Default,
) {
    Surface(
        modifier = modifier.size(size.diameter),
        shape = CircleShape,
        color = containerColor,
        contentColor = contentColor,
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(20.dp))
        }
    }
}

@Composable
private fun StatusIconSet() {
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
        StatusIcon(TrackedItemKind.Insurance, ItemStatus.Ok)
        StatusIcon(TrackedItemKind.Oil, ItemStatus.DueSoon)
        StatusIcon(TrackedItemKind.Inspection, ItemStatus.Overdue)
        StatusIcon(TrackedItemKind.Kasko, ItemStatus.Ok)
        StatusIcon(TrackedItemKind.Mtv, ItemStatus.Ok, size = StatusIconSize.Large)
    }
}

@Preview(name = "Status icons") @Composable
private fun StatusIconPreview() = PreviewContainer { StatusIconSet() }

@Preview(name = "Status icons · dark") @Composable
private fun StatusIconDarkPreview() = PreviewContainer(darkTheme = true) { StatusIconSet() }
