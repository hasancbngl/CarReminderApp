package com.hasancbngl.carreminderapp.core.designsystem.component

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.hasancbngl.carreminderapp.core.designsystem.theme.AppTheme

/** Progress colour: primary below 90%, amber from 90% (where the km alert fires), red from 100%. */
enum class ProgressTone { Normal, DueSoon, Overdue }

/** Tone for a used-up [fraction] of the oil interval (1.0 = 100%). NaN counts as nothing used. */
fun progressToneFor(fraction: Float): ProgressTone = when {
    fraction.isNaN() -> ProgressTone.Normal
    fraction >= 1f -> ProgressTone.Overdue
    fraction >= 0.9f -> ProgressTone.DueSoon
    else -> ProgressTone.Normal
}

/** Clamps [fraction] to what the bar can draw: 0..1, NaN → 0. */
fun progressFillFor(fraction: Float): Float =
    if (fraction.isNaN()) 0f else fraction.coerceIn(0f, 1f)

/** 8 dp km progress bar for the oil card. Tone follows [progressToneFor]. */
@Composable
fun AppLinearProgress(
    fraction: Float,
    modifier: Modifier = Modifier,
) {
    val color = when (progressToneFor(fraction)) {
        ProgressTone.Normal -> MaterialTheme.colorScheme.primary
        ProgressTone.DueSoon -> AppTheme.colors.statusSoonAccent
        ProgressTone.Overdue -> AppTheme.colors.statusOverAccent
    }
    val fill = progressFillFor(fraction)
    LinearProgressIndicator(
        progress = { fill },
        modifier = modifier
            .fillMaxWidth()
            .height(8.dp)
            .clip(RoundedCornerShape(4.dp)),
        color = color,
        trackColor = AppTheme.colors.progressTrack,
        strokeCap = StrokeCap.Round,
        gapSize = 0.dp,
        drawStopIndicator = {},
    )
}

@Preview(name = "45%", widthDp = 360) @Composable
private fun Progress45Preview() = PreviewContainer { AppLinearProgress(0.45f) }

@Preview(name = "94% · due soon", widthDp = 360) @Composable
private fun Progress94Preview() = PreviewContainer { AppLinearProgress(0.94f) }

@Preview(name = "100% · overdue", widthDp = 360) @Composable
private fun Progress100Preview() = PreviewContainer { AppLinearProgress(1.025f) }

@Preview(name = "Dark", widthDp = 360) @Composable
private fun ProgressDarkPreview() = PreviewContainer(darkTheme = true) {
    AppLinearProgress(0.45f)
    AppLinearProgress(0.94f)
    AppLinearProgress(1.025f)
}
