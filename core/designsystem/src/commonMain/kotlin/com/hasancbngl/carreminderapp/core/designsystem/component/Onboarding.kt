package com.hasancbngl.carreminderapp.core.designsystem.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hasancbngl.carreminderapp.core.designsystem.icon.AppIcons
import com.hasancbngl.carreminderapp.core.designsystem.icon.TrackedItemKind
import com.hasancbngl.carreminderapp.core.designsystem.theme.AppTheme
import com.hasancbngl.carreminderapp.core.designsystem.theme.tabularNums

/*
 * Onboarding building blocks, from design/system/splash.html (A · Carousel, the launch splash).
 * The illustrations are decorative miniatures of real components: nothing in them is interactive.
 */

/**
 * One carousel page (`.ob-art` + `.ob-txt`): a 352 dp `primaryContainer` illustration box with
 * [art] centred in it, then [title] and [body]. Scrolls when large text doesn't fit.
 */
@Composable
fun OnboardingPage(
    title: String,
    body: String,
    modifier: Modifier = Modifier,
    art: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp),
    ) {
        Surface(
            modifier = Modifier.padding(top = 4.dp).fillMaxWidth().height(352.dp),
            shape = AppTheme.shapes.xxl,
            color = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
                horizontalAlignment = Alignment.CenterHorizontally,
                content = art,
            )
        }
        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(top = 28.dp),
        )
        Text(
            text = body,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 12.dp, bottom = 16.dp),
        )
    }
}

/**
 * A tracked-item row in an illustration (`.mini-row`): status circle, title and optional
 * subtitle, then at most one trailing element: a status chip, a primary action label or a check.
 */
@Composable
fun IllustrationRow(
    kind: TrackedItemKind,
    status: ItemStatus,
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    chipText: String? = null,
    actionLabel: String? = null,
    showCheck: Boolean = false,
) {
    Row(
        modifier = modifier.fillMaxWidth().heightIn(min = 52.dp).padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        StatusIcon(kind = kind, status = status)
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
            if (subtitle != null) {
                Text(subtitle, style = MaterialTheme.typography.bodySmall.tabularNums(), color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        when {
            chipText != null -> StatusChip(text = chipText, status = status)
            actionLabel != null -> Text(
                text = actionLabel,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(horizontal = 8.dp),
            )
            showCheck -> Icon(AppIcons.Check, contentDescription = null, modifier = Modifier.size(20.dp))
        }
    }
}

/** The miniature car card in an illustration (`.mini-car`): plate and name, then the most urgent item. */
@Composable
fun IllustrationCarCard(
    plate: String,
    name: String,
    kind: TrackedItemKind,
    status: ItemStatus,
    title: String,
    subtitle: String,
    chipText: String,
    modifier: Modifier = Modifier,
) {
    AppCard(modifier = modifier, tone = AppCardTone.Raised) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                PlateTag(plate = plate)
                Text(name, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatusIcon(kind = kind, status = status)
                Column(modifier = Modifier.weight(1f)) {
                    Text(title, style = MaterialTheme.typography.titleSmall)
                    Text(subtitle, style = MaterialTheme.typography.bodySmall.tabularNums(), color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                StatusChip(text = chipText, status = status)
            }
        }
    }
}

/**
 * A raised chip in an illustration: `.art-chips .status` (28 dp, 8 dp corners) or, with [pill],
 * `.roll` (36 dp pill). Shows [text], then [mutedText] in onSurfaceVariant, then [trailingText].
 */
@Composable
fun IllustrationChip(
    text: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    mutedText: String? = null,
    trailingText: String? = null,
    pill: Boolean = false,
) {
    Surface(
        modifier = modifier,
        shape = if (pill) AppTheme.shapes.full else AppTheme.shapes.md,
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        contentColor = MaterialTheme.colorScheme.onSurface,
        shadowElevation = AppTheme.elevation.level1,
    ) {
        Row(
            modifier = Modifier
                .height(if (pill) 36.dp else 28.dp)
                .padding(horizontal = if (pill) 14.dp else 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(if (pill) 8.dp else 6.dp),
        ) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(if (pill) 18.dp else 16.dp))
            val style = TextStyle(fontSize = 13.sp, lineHeight = 16.sp, fontWeight = FontWeight.Medium).tabularNums()
            Text(text, style = style, maxLines = 1)
            if (mutedText != null) Text(mutedText, style = style, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
            if (trailingText != null) Text(trailingText, style = style, maxLines = 1)
        }
    }
}

/** The branded hold screen while the app loads: icon tile, app name and tagline, centred. */
@Composable
fun BrandSplash(
    appName: String,
    tagline: String,
    modifier: Modifier = Modifier,
) {
    Surface(modifier = modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Box(contentAlignment = Alignment.Center) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                AppIconTile(size = AppIconTileSize.Large)
                Spacer(Modifier.height(20.dp))
                Text(appName, style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.onSurface)
                Text(
                    text = tagline,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 8.dp),
                )
            }
        }
    }
}

// ---------------------------------------------------------------- previews

@Composable
private fun SamplePage(darkTheme: Boolean, fontScale: Float = 1f) = PreviewContainer(darkTheme = darkTheme, fontScale = fontScale) {
    OnboardingPage(
        title = "See what’s due at a glance",
        body = "Items due within 14 days turn amber, overdue ones turn red. Tap Mark done and the next due date moves forward.",
    ) {
        AppCard(tone = AppCardTone.Raised) {
            IllustrationRow(TrackedItemKind.Insurance, ItemStatus.Overdue, "Insurance", chipText = "3 days overdue")
            AppDivider()
            IllustrationRow(TrackedItemKind.Oil, ItemStatus.DueSoon, "Oil change", chipText = "5 days")
            AppDivider()
            IllustrationRow(TrackedItemKind.Inspection, ItemStatus.Ok, "Vehicle inspection", subtitle = "20 Aug 2027", actionLabel = "Mark done")
        }
        IllustrationChip(text = "Insurance", icon = AppIcons.Check, mutedText = "14 Mar 2027 →", trailingText = "14 Mar 2028", pill = true)
    }
}

@Preview(name = "Page", widthDp = 390, heightDp = 720) @Composable
private fun OnboardingPagePreview() = SamplePage(darkTheme = false)

@Preview(name = "Page · dark", widthDp = 390, heightDp = 720) @Composable
private fun OnboardingPageDarkPreview() = SamplePage(darkTheme = true)

@Preview(name = "Page · font scale 2x", widthDp = 390, heightDp = 720) @Composable
private fun OnboardingPageFontScalePreview() = SamplePage(darkTheme = false, fontScale = 2f)

@Composable
private fun Illustrations(darkTheme: Boolean) = PreviewContainer(darkTheme = darkTheme) {
    IllustrationCarCard("34 ABC 123", "Fiat Egea 2021", TrackedItemKind.Oil, ItemStatus.DueSoon, "Oil change", "14 Mar 2027", "5 days")
    AppCard(tone = AppCardTone.Raised) {
        IllustrationRow(TrackedItemKind.Insurance, ItemStatus.Ok, "Insurance", showCheck = true)
        AppDivider()
        IllustrationRow(TrackedItemKind.Mtv, ItemStatus.Ok, "MTV", showCheck = true)
    }
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        IllustrationChip(text = "14 days", icon = AppIcons.Bell)
        IllustrationChip(text = "10:00", icon = AppIcons.Clock)
    }
}

@Preview(name = "Illustration pieces", widthDp = 360) @Composable
private fun IllustrationsPreview() = Illustrations(darkTheme = false)

@Preview(name = "Illustration pieces · dark", widthDp = 360) @Composable
private fun IllustrationsDarkPreview() = Illustrations(darkTheme = true)

@Preview(name = "Row · long Turkish title · narrow", widthDp = 280) @Composable
private fun IllustrationRowLongPreview() = PreviewContainer {
    AppCard(tone = AppCardTone.Raised) {
        IllustrationRow(TrackedItemKind.Inspection, ItemStatus.Overdue, "Araç muayenesi", chipText = "3 gün gecikti")
    }
}

@Preview(name = "Brand splash", widthDp = 390, heightDp = 600) @Composable
private fun BrandSplashPreview() = AppTheme { BrandSplash("Car Reminder", "Never miss a car deadline.") }

@Preview(name = "Brand splash · dark · Turkish", widthDp = 390, heightDp = 600) @Composable
private fun BrandSplashDarkPreview() = AppTheme(darkTheme = true) {
    BrandSplash("Car Reminder", "Aracınızla ilgili hiçbir tarihi kaçırmayın.")
}
