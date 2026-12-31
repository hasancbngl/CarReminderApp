package com.hasancbngl.carreminderapp.core.designsystem.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.hasancbngl.carreminderapp.core.designsystem.theme.AppTheme

/** Card looks from Components · Cards & lists. */
enum class AppCardTone {
    /** surfaceContainerLowest with a 1 dp outlineVariant border. */
    Outlined,

    /** Outlined with the due-soon outline colour. */
    OutlinedDueSoon,

    /** Outlined with the overdue outline colour. */
    OutlinedOverdue,

    /** secondaryContainer, no border (fresh km card). */
    Tonal,

    /** Due-soon container, no border (stale km card). */
    FilledDueSoon,

    /** surfaceContainerLowest, no border, elevation 1: cards inside onboarding illustrations (`.ob-art .card`). */
    Raised,
}

/** Flat card, 16 dp corners. Clickable when [onClick] is set (the car card). Content has no padding. */
@Composable
fun AppCard(
    modifier: Modifier = Modifier,
    tone: AppCardTone = AppCardTone.Outlined,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val (container, contentColor, borderColor) = when (tone) {
        AppCardTone.Outlined -> Triple(colors.surfaceContainerLowest, colors.onSurface, colors.outlineVariant)
        AppCardTone.OutlinedDueSoon -> Triple(colors.surfaceContainerLowest, colors.onSurface, AppTheme.colors.statusSoonOutline)
        AppCardTone.OutlinedOverdue -> Triple(colors.surfaceContainerLowest, colors.onSurface, AppTheme.colors.statusOverOutline)
        AppCardTone.Tonal -> Triple(colors.secondaryContainer, colors.onSecondaryContainer, null)
        AppCardTone.FilledDueSoon -> Triple(AppTheme.colors.statusSoonContainer, AppTheme.colors.statusSoonOn, null)
        AppCardTone.Raised -> Triple(colors.surfaceContainerLowest, colors.onSurface, null)
    }
    val cardColors = CardDefaults.outlinedCardColors(containerColor = container, contentColor = contentColor)
    val elevation = CardDefaults.outlinedCardElevation(
        defaultElevation = if (tone == AppCardTone.Raised) AppTheme.elevation.level1 else AppTheme.elevation.level0,
    )
    val border = borderColor?.let { BorderStroke(1.dp, it) } ?: BorderStroke(0.dp, Color.Transparent)
    val shape = AppTheme.shapes.xl
    val fullWidth = modifier.fillMaxWidth()
    if (onClick != null) {
        OutlinedCard(onClick = onClick, modifier = fullWidth, shape = shape, colors = cardColors, elevation = elevation, border = border, content = content)
    } else {
        OutlinedCard(modifier = fullWidth, shape = shape, colors = cardColors, elevation = elevation, border = border, content = content)
    }
}

@Composable
private fun CardTones(darkTheme: Boolean) = PreviewContainer(darkTheme = darkTheme) {
    AppCardTone.entries.forEach { tone ->
        AppCard(tone = tone) {
            Text(tone.name, modifier = Modifier.padding(16.dp), style = MaterialTheme.typography.titleMedium)
        }
    }
}

@Preview(name = "Card tones", widthDp = 360) @Composable
private fun CardTonesPreview() = CardTones(darkTheme = false)

@Preview(name = "Card tones · dark", widthDp = 360) @Composable
private fun CardTonesDarkPreview() = CardTones(darkTheme = true)
