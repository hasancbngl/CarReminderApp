package com.hasancbngl.carreminderapp.core.designsystem.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.intl.Locale
import androidx.compose.ui.text.toUpperCase
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hasancbngl.carreminderapp.core.designsystem.theme.AppTheme
import com.hasancbngl.carreminderapp.core.designsystem.theme.tabularNums

/**
 * Top of car detail: current km and the main “Update km” action. When [stale]
 * (last entry more than 14 days old) it turns into the amber nudge.
 */
@Composable
fun KmCard(
    label: String,
    kmText: String,
    updatedText: String,
    buttonText: String,
    onUpdateClick: () -> Unit,
    modifier: Modifier = Modifier,
    stale: Boolean = false,
) {
    AppCard(modifier = modifier, tone = if (stale) AppCardTone.FilledDueSoon else AppCardTone.Tonal) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(text = label.toUpperCase(Locale.current), style = AppTheme.typography.overline)
                Text(
                    text = kmText,
                    style = MaterialTheme.typography.headlineSmall.copy(letterSpacing = 0.sp).tabularNums(),
                )
                Text(text = updatedText, style = MaterialTheme.typography.bodySmall.copy(letterSpacing = 0.sp))
            }
            AppButton(text = buttonText, onClick = onUpdateClick)
        }
    }
}

@Preview(name = "Fresh", widthDp = 360) @Composable
private fun KmFreshPreview() = PreviewContainer {
    KmCard("Current km", "93,400 km", "Updated 3 days ago", "Update km", onUpdateClick = {})
}

@Preview(name = "Stale · more than 14 days", widthDp = 360) @Composable
private fun KmStalePreview() = PreviewContainer {
    KmCard("Current km", "93,400 km", "Last updated 20 days ago. What's your km now?", "Update km", onUpdateClick = {}, stale = true)
}

@Preview(name = "Fresh · dark", widthDp = 360) @Composable
private fun KmFreshDarkPreview() = PreviewContainer(darkTheme = true) {
    KmCard("Current km", "93,400 km", "Updated 3 days ago", "Update km", onUpdateClick = {})
}

@Preview(name = "Stale · dark", widthDp = 360) @Composable
private fun KmStaleDarkPreview() = PreviewContainer(darkTheme = true) {
    KmCard("Current km", "93,400 km", "Last updated 20 days ago. What's your km now?", "Update km", onUpdateClick = {}, stale = true)
}

@Preview(name = "Font scale 2x", widthDp = 360) @Composable
private fun KmFontScalePreview() = PreviewContainer(fontScale = 2f) {
    KmCard("Current km", "93,400 km", "Last updated 20 days ago. What's your km now?", "Update km", onUpdateClick = {}, stale = true)
}
