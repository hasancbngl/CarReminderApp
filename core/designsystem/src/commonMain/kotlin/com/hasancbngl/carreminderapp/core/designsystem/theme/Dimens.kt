package com.hasancbngl.carreminderapp.core.designsystem.theme

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Shape tokens (tokens.css `--r-*`). */
@Immutable
data class AppShapes(
    /** 4: snackbar, menu. */
    val xs: Shape = RoundedCornerShape(4.dp),
    /** 6: plate tag. */
    val sm: Shape = RoundedCornerShape(6.dp),
    /** 8: text field, status chip, filter chip. */
    val md: Shape = RoundedCornerShape(8.dp),
    /** 12: banner, info box. */
    val lg: Shape = RoundedCornerShape(12.dp),
    /** 16: card, FAB. */
    val xl: Shape = RoundedCornerShape(16.dp),
    /** 28: bottom sheet, dialog. */
    val xxl: Shape = RoundedCornerShape(28.dp),
    /** Pill: buttons, icon buttons, switch. */
    val full: Shape = CircleShape,
)

internal val MaterialShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

/** Spacing on the 4 pt grid (tokens.css `--sp-*`). */
@Immutable
data class AppSpacing(
    val sp1: Dp = 4.dp,
    val sp2: Dp = 8.dp,
    val sp3: Dp = 12.dp,
    val sp4: Dp = 16.dp,
    val sp5: Dp = 20.dp,
    val sp6: Dp = 24.dp,
    val sp8: Dp = 32.dp,
    val sp10: Dp = 40.dp,
)

/**
 * Elevation tokens (tokens.css `--elev-*`) as Compose shadow elevations.
 * 0: outlined cards · 1: sheet, filled button hover · 2: menu · 3: FAB, dialog, snackbar · 4: system alerts.
 */
@Immutable
data class AppElevation(
    val level0: Dp = 0.dp,
    val level1: Dp = 1.dp,
    val level2: Dp = 3.dp,
    val level3: Dp = 6.dp,
    val level4: Dp = 8.dp,
)

internal val LocalAppShapes = staticCompositionLocalOf { AppShapes() }
internal val LocalAppSpacing = staticCompositionLocalOf { AppSpacing() }
internal val LocalAppElevation = staticCompositionLocalOf { AppElevation() }
