package com.hasancbngl.carreminderapp.core.designsystem.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/** App-specific status roles from tokens.css (`--status-*`, `--progress-track`). */
@Immutable
data class AppColors(
    val statusOkContainer: Color,
    val statusOkOn: Color,
    val statusSoonContainer: Color,
    val statusSoonOn: Color,
    val statusSoonAccent: Color,
    val statusSoonOutline: Color,
    val statusOverContainer: Color,
    val statusOverOn: Color,
    val statusOverAccent: Color,
    val statusOverOutline: Color,
    val progressTrack: Color,
)

internal val LightAppColors = AppColors(
    statusOkContainer = Color(0xFFE8EBF0),
    statusOkOn = Color(0xFF3E4652),
    statusSoonContainer = Color(0xFFFFE7C2),
    statusSoonOn = Color(0xFF7A4100),
    statusSoonAccent = Color(0xFFC77A12),
    statusSoonOutline = Color(0xFFF2D7A6),
    statusOverContainer = Color(0xFFFFDAD6),
    statusOverOn = Color(0xFF93000A),
    statusOverAccent = Color(0xFFBA1A1A),
    statusOverOutline = Color(0xFFF5B8B1),
    progressTrack = Color(0xFFEBEDF1),
)

internal val DarkAppColors = AppColors(
    statusOkContainer = Color(0xFF2E333B),
    statusOkOn = Color(0xFFC9CED8),
    statusSoonContainer = Color(0xFF4A2F00),
    statusSoonOn = Color(0xFFFFDDB3),
    statusSoonAccent = Color(0xFFFFB95C),
    statusSoonOutline = Color(0xFF6B4600),
    statusOverContainer = Color(0xFF5C0A0B),
    statusOverOn = Color(0xFFFFDAD6),
    statusOverAccent = Color(0xFFFFB4AB),
    statusOverOutline = Color(0xFF8C1D18),
    progressTrack = Color(0xFF2E333B),
)

internal val LocalAppColors = staticCompositionLocalOf { LightAppColors }
