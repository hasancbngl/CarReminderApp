package com.hasancbngl.carreminderapp.core.designsystem.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hasancbngl.carreminderapp.core.designsystem.icon.AppIcons
import com.hasancbngl.carreminderapp.core.designsystem.icon.withStroke

/** Primary art (first car) or neutral art (no history, no filter matches). */
enum class EmptyStateArt { Primary, Neutral }

/** Empty state: 96 dp art circle, title, body and an optional [action] (e.g. an [AppButton]). */
@Composable
fun EmptyState(
    icon: ImageVector,
    title: String,
    body: String,
    modifier: Modifier = Modifier,
    art: EmptyStateArt = EmptyStateArt.Neutral,
    action: (@Composable () -> Unit)? = null,
) {
    val (container, content) = when (art) {
        EmptyStateArt.Primary -> MaterialTheme.colorScheme.primaryContainer to MaterialTheme.colorScheme.onPrimaryContainer
        EmptyStateArt.Neutral -> MaterialTheme.colorScheme.surfaceContainerHigh to MaterialTheme.colorScheme.onSurfaceVariant
    }
    val artIcon = remember(icon) { icon.withStroke(1.5f) }
    Column(
        modifier = modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Surface(modifier = Modifier.size(96.dp), shape = CircleShape, color = container, contentColor = content) {
            Box(contentAlignment = Alignment.Center) {
                Icon(artIcon, contentDescription = null, modifier = Modifier.size(44.dp))
            }
        }
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 8.dp),
        )
        Text(
            text = body,
            style = MaterialTheme.typography.bodyMedium.copy(letterSpacing = 0.sp),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.widthIn(max = 280.dp),
        )
        action?.invoke()
    }
}

@Preview(name = "First car", widthDp = 360) @Composable
private fun EmptyFirstCarPreview() = PreviewContainer {
    AppCard {
        EmptyState(
            icon = AppIcons.Car,
            title = "Add your first car",
            body = "Track insurance, kasko, vehicle inspection, oil change and MTV in one place. Everything stays on this phone.",
            art = EmptyStateArt.Primary,
        ) {
            AppButton("Add car", onClick = {}, size = AppButtonSize.Large, leadingIcon = AppIcons.Plus)
        }
    }
}

@Preview(name = "No history", widthDp = 360) @Composable
private fun EmptyHistoryPreview() = PreviewContainer {
    AppCard {
        EmptyState(
            icon = AppIcons.History,
            title = "No history yet",
            body = "Every time you mark something done, it's saved here with its date, km and note.",
        )
    }
}

@Preview(name = "No filter matches", widthDp = 360) @Composable
private fun EmptyFilterPreview() = PreviewContainer {
    AppCard {
        EmptyState(icon = AppIcons.Receipt, title = "No MTV records", body = "Nothing matches this filter.") {
            AppButton("Show all", onClick = {}, variant = AppButtonVariant.Text)
        }
    }
}

@Preview(name = "First car · dark", widthDp = 360) @Composable
private fun EmptyDarkPreview() = PreviewContainer(darkTheme = true) {
    AppCard {
        EmptyState(
            icon = AppIcons.Car,
            title = "Add your first car",
            body = "Track insurance, kasko, vehicle inspection, oil change and MTV in one place. Everything stays on this phone.",
            art = EmptyStateArt.Primary,
        ) {
            AppButton("Add car", onClick = {}, size = AppButtonSize.Large, leadingIcon = AppIcons.Plus)
        }
    }
}

@Preview(name = "Font scale 2x", widthDp = 360) @Composable
private fun EmptyFontScalePreview() = PreviewContainer(fontScale = 2f) {
    EmptyState(icon = AppIcons.Receipt, title = "No MTV records", body = "Nothing matches this filter.") {
        AppButton("Show all", onClick = {}, variant = AppButtonVariant.Text)
    }
}
