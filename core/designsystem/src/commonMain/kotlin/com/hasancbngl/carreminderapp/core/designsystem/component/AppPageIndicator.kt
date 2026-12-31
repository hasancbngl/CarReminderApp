package com.hasancbngl.carreminderapp.core.designsystem.component

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.layout.layout
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp

/** `--ease-standard` and `--dur-medium` from tokens.css. */
private val StandardEasing = CubicBezierEasing(0.2f, 0f, 0f, 1f)
private const val DURATION_MEDIUM_MS = 300

/**
 * Carousel page indicator (`.page-dots`): 8 dp dots, the current one a 24 dp `primary` pill.
 * Tapping a dot calls [onDotClick] with its index. [dotContentDescription] announces e.g. "2 / 4".
 */
@Composable
fun AppPageIndicator(
    pageCount: Int,
    currentPage: Int,
    onDotClick: (Int) -> Unit,
    dotContentDescription: @Composable (page: Int) -> String,
    modifier: Modifier = Modifier,
) {
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        repeat(pageCount) { page ->
            val selected = page == currentPage
            val width = animateDpAsState(
                targetValue = if (selected) 24.dp else 8.dp,
                animationSpec = tween(DURATION_MEDIUM_MS, easing = StandardEasing),
            )
            val color = animateColorAsState(
                targetValue = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                animationSpec = tween(DURATION_MEDIUM_MS, easing = StandardEasing),
            )
            val description = dotContentDescription(page)
            Box(
                modifier = Modifier
                    .selectable(selected = selected, role = Role.Tab, onClick = { onDotClick(page) })
                    .semantics { contentDescription = description }
                    .padding(horizontal = 4.dp, vertical = 8.dp)
                    // Deferred reads: the animation runs in layout and draw, not composition.
                    .layout { measurable, _ ->
                        val w = width.value.roundToPx()
                        val h = 8.dp.roundToPx()
                        val placeable = measurable.measure(Constraints.fixed(w, h))
                        layout(w, h) { placeable.place(0, 0) }
                    }
                    .drawBehind { drawRoundRect(color.value, cornerRadius = CornerRadius(size.height / 2)) },
            )
        }
    }
}

@Composable
private fun Indicators(darkTheme: Boolean) = PreviewContainer(darkTheme = darkTheme) {
    (0 until 4).forEach { current ->
        AppPageIndicator(pageCount = 4, currentPage = current, onDotClick = {}, dotContentDescription = { "${it + 1} / 4" })
    }
}

@Preview(name = "Each page of 4") @Composable
private fun AppPageIndicatorPreview() = Indicators(darkTheme = false)

@Preview(name = "Each page of 4 · dark") @Composable
private fun AppPageIndicatorDarkPreview() = Indicators(darkTheme = true)
