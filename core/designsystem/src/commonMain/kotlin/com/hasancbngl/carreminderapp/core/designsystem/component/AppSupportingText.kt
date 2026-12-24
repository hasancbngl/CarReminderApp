package com.hasancbngl.carreminderapp.core.designsystem.component

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.sp

/** Body (14/20) for the car list summary; Small (13/18) for notes under lists and in sheets. */
enum class SupportingTextSize { Body, Small }

/**
 * Secondary text in onSurfaceVariant: the car list summary (“3 cars · 1 overdue”), notes like
 * “MTV tracking is off for this car.”, the language hint in Settings and the edit-record note.
 */
@Composable
fun AppSupportingText(
    text: String,
    modifier: Modifier = Modifier,
    size: SupportingTextSize = SupportingTextSize.Small,
) {
    val style = when (size) {
        SupportingTextSize.Body -> MaterialTheme.typography.bodyMedium
        SupportingTextSize.Small -> MaterialTheme.typography.bodySmall
    }
    Text(
        text = text,
        style = style.copy(letterSpacing = 0.sp),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = modifier,
    )
}

@Preview(name = "Body · car list summary") @Composable
private fun SupportingBodyPreview() = PreviewContainer {
    AppSupportingText("3 cars · 1 overdue · 1 due soon", size = SupportingTextSize.Body)
}

@Preview(name = "Small · note", widthDp = 360) @Composable
private fun SupportingSmallPreview() = PreviewContainer {
    AppSupportingText("No kasko set. Add a kasko end date in Edit car to track it.")
}

@Preview(name = "Dark", widthDp = 360) @Composable
private fun SupportingDarkPreview() = PreviewContainer(darkTheme = true) {
    AppSupportingText("3 cars · 1 overdue · 1 due soon", size = SupportingTextSize.Body)
    AppSupportingText("Editing or deleting a record doesn't change due dates. To fix a due date, edit the car.")
}
