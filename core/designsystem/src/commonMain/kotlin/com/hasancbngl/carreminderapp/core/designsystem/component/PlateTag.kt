package com.hasancbngl.carreminderapp.core.designsystem.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.hasancbngl.carreminderapp.core.designsystem.theme.AppTheme

enum class PlateTagSize { Default, Large }

/**
 * Roboto Mono plate in an outline. Displays [plate] as given: normalising
 * (“34ABC123” → “34 ABC 123”) is the caller's job.
 */
@Composable
fun PlateTag(
    plate: String,
    modifier: Modifier = Modifier,
    size: PlateTagSize = PlateTagSize.Default,
) {
    val large = size == PlateTagSize.Large
    Surface(
        modifier = modifier,
        shape = AppTheme.shapes.sm,
        color = Color.Transparent,
        contentColor = MaterialTheme.colorScheme.onSurface,
        border = BorderStroke(if (large) 2.dp else 1.5.dp, MaterialTheme.colorScheme.onSurface),
    ) {
        Text(
            text = plate,
            style = if (large) AppTheme.typography.plateTag else AppTheme.typography.plate,
            maxLines = 1,
            softWrap = false,
            modifier = Modifier.padding(
                horizontal = if (large) 10.dp else 8.dp,
                vertical = if (large) 3.dp else 2.dp,
            ),
        )
    }
}

@Preview(name = "Default") @Composable
private fun PlateDefaultPreview() = PreviewContainer { PlateTag("34 ABC 123") }

@Preview(name = "Short") @Composable
private fun PlateShortPreview() = PreviewContainer { PlateTag("35 RTY 77") }

@Preview(name = "Large") @Composable
private fun PlateLargePreview() = PreviewContainer { PlateTag("06 KLM 482", size = PlateTagSize.Large) }

@Preview(name = "Dark") @Composable
private fun PlateDarkPreview() = PreviewContainer(darkTheme = true) { PlateTag("34 ABC 123") }
