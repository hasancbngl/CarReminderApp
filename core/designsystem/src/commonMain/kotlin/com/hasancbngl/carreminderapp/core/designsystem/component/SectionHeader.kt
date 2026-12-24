package com.hasancbngl.carreminderapp.core.designsystem.component

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.intl.Locale
import androidx.compose.ui.text.toUpperCase
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hasancbngl.carreminderapp.core.designsystem.theme.AppTheme

/**
 * Uppercase section header in lists and forms (`.sec-h`). Uppercases with the current
 * locale, so Turkish “i” becomes “İ”.
 */
@Composable
fun SectionHeader(
    text: String,
    modifier: Modifier = Modifier,
) {
    Text(
        text = text.toUpperCase(Locale.current),
        style = AppTheme.typography.overline,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = modifier.padding(start = 4.dp, end = 4.dp, top = 8.dp),
    )
}

/** Month heading in History (“December 2026”). */
@Composable
fun HistoryMonthHeader(
    text: String,
    modifier: Modifier = Modifier,
) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp, lineHeight = 18.sp, letterSpacing = 0.sp),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = modifier.padding(start = 16.dp, end = 4.dp, top = 16.dp, bottom = 8.dp),
    )
}

/** 1 dp outlineVariant divider between rows. */
@Composable
fun AppDivider(modifier: Modifier = Modifier) {
    HorizontalDivider(modifier = modifier, thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)
}

@Preview(name = "Headers") @Composable
private fun HeadersPreview() = PreviewContainer {
    SectionHeader("Current km")
    HistoryMonthHeader("December 2026")
    AppDivider()
}

@Preview(name = "Headers · dark") @Composable
private fun HeadersDarkPreview() = PreviewContainer(darkTheme = true) {
    SectionHeader("Current km")
    HistoryMonthHeader("December 2026")
    AppDivider()
}
