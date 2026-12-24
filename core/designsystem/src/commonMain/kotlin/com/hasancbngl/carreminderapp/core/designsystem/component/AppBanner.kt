package com.hasancbngl.carreminderapp.core.designsystem.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hasancbngl.carreminderapp.core.designsystem.icon.AppIcons
import com.hasancbngl.carreminderapp.core.designsystem.theme.AppTheme

/** Info (secondaryContainer), Warning (due-soon amber) or Error (overdue red). */
enum class BannerTone { Info, Warning, Error }

/**
 * Inline message at the top of a screen's content, for situations that last.
 * [title] is shown bold, followed by [body]. Put [AppButton]s in [actions] (end-aligned).
 */
@Composable
fun AppBanner(
    icon: ImageVector,
    title: String,
    body: String,
    modifier: Modifier = Modifier,
    tone: BannerTone = BannerTone.Info,
    actions: (@Composable RowScope.() -> Unit)? = null,
) {
    val (container, content, iconTint) = when (tone) {
        BannerTone.Info -> Triple(
            MaterialTheme.colorScheme.secondaryContainer,
            MaterialTheme.colorScheme.onSecondaryContainer,
            MaterialTheme.colorScheme.primary,
        )
        BannerTone.Warning -> Triple(AppTheme.colors.statusSoonContainer, AppTheme.colors.statusSoonOn, AppTheme.colors.statusSoonOn)
        BannerTone.Error -> Triple(AppTheme.colors.statusOverContainer, AppTheme.colors.statusOverOn, AppTheme.colors.statusOverOn)
    }
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = AppTheme.shapes.lg,
        color = container,
        contentColor = content,
    ) {
        Row(
            modifier = Modifier.padding(start = 14.dp, top = 12.dp, end = 8.dp, bottom = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.padding(top = 2.dp).size(20.dp))
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(text = boldLead(title, body), style = bannerTextStyle())
                if (actions != null) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.End),
                        content = actions,
                    )
                }
            }
        }
    }
}

/** Info box used inside sheets. Pass bold parts as [SpanStyle] spans in [text]. */
@Composable
fun AppInfoBox(
    text: AnnotatedString,
    modifier: Modifier = Modifier,
    icon: ImageVector = AppIcons.Info,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = AppTheme.shapes.lg,
        color = MaterialTheme.colorScheme.secondaryContainer,
        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
            Text(text = text, style = bannerTextStyle(), modifier = Modifier.weight(1f))
        }
    }
}

/** Bold span style for [AppInfoBox] text (weight 500). */
val InfoBoxEmphasis: SpanStyle = SpanStyle(fontWeight = FontWeight.Medium)

private fun boldLead(title: String, body: String): AnnotatedString = buildAnnotatedString {
    withStyle(InfoBoxEmphasis) { append(title) }
    append(" ")
    append(body)
}

@Composable
private fun bannerTextStyle() = MaterialTheme.typography.bodyMedium.copy(letterSpacing = 0.sp)

@Preview(name = "Info · notifications off", widthDp = 360) @Composable
private fun InfoBannerPreview() = PreviewContainer {
    AppBanner(
        icon = AppIcons.Bell,
        title = "Reminders are off.",
        body = "Turn on notifications so you hear about due dates 14, 7 and 3 days ahead.",
    ) {
        AppButton("Not now", onClick = {}, variant = AppButtonVariant.Text)
        AppButton("Turn on", onClick = {}, variant = AppButtonVariant.Tonal)
    }
}

@Preview(name = "Warning · km nudge", widthDp = 360) @Composable
private fun WarningBannerPreview() = PreviewContainer {
    AppBanner(
        icon = AppIcons.Gauge,
        title = "What's your km now?",
        body = "Last update was 20 days ago, so the oil estimate may be off.",
        tone = BannerTone.Warning,
    ) {
        AppButton("Update km", onClick = {}, variant = AppButtonVariant.TextInherit)
    }
}

@Preview(name = "Error · overdue summary, no actions", widthDp = 360) @Composable
private fun ErrorBannerPreview() = PreviewContainer {
    AppBanner(
        icon = AppIcons.Alert,
        title = "2 items are overdue.",
        body = "Vehicle inspection was due 5 days ago.",
        tone = BannerTone.Error,
    )
}

@Preview(name = "Info box", widthDp = 360) @Composable
private fun InfoBoxPreview() = PreviewContainer {
    AppInfoBox(
        text = buildAnnotatedString {
            append("Next oil change at ")
            withStyle(InfoBoxEmphasis) { append("103,400 km") }
            append(" or by ")
            withStyle(InfoBoxEmphasis) { append("21 Dec 2027") }
            append(", whichever comes first.")
        },
    )
}

@Preview(name = "All banners · dark", widthDp = 360) @Composable
private fun BannersDarkPreview() = PreviewContainer(darkTheme = true) {
    AppBanner(AppIcons.Bell, "Reminders are off.", "Turn on notifications so you hear about due dates 14, 7 and 3 days ahead.") {
        AppButton("Not now", onClick = {}, variant = AppButtonVariant.Text)
        AppButton("Turn on", onClick = {}, variant = AppButtonVariant.Tonal)
    }
    AppBanner(AppIcons.Gauge, "What's your km now?", "Last update was 20 days ago, so the oil estimate may be off.", tone = BannerTone.Warning) {
        AppButton("Update km", onClick = {}, variant = AppButtonVariant.TextInherit)
    }
    AppBanner(AppIcons.Alert, "2 items are overdue.", "Vehicle inspection was due 5 days ago.", tone = BannerTone.Error)
}
