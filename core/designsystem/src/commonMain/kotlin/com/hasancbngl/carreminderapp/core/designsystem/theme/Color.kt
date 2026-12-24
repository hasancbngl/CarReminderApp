package com.hasancbngl.carreminderapp.core.designsystem.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

// Raw palette from design/system/tokens.css. Theme definitions only: components read
// MaterialTheme.colorScheme / AppTheme.colors, never these values.

internal val LightColorScheme = lightColorScheme(
    primary = Color(0xFF0B57D0),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFD3E3FD),
    onPrimaryContainer = Color(0xFF0B3D78),
    secondary = Color(0xFF535F70),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFE9EEF6),
    onSecondaryContainer = Color(0xFF1F2A3C),
    error = Color(0xFFBA1A1A),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF93000A),
    background = Color(0xFFF6F7F9),
    onBackground = Color(0xFF1B1F24),
    surface = Color(0xFFF6F7F9),
    onSurface = Color(0xFF1B1F24),
    surfaceVariant = Color(0xFFDFE2E7),
    onSurfaceVariant = Color(0xFF5A6270),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF0F2F5),
    surfaceContainer = Color(0xFFEBEDF1),
    surfaceContainerHigh = Color(0xFFE5E8EC),
    surfaceContainerHighest = Color(0xFFDFE2E7),
    outline = Color(0xFF8A919C),
    outlineVariant = Color(0xFFE3E6EB),
    inverseSurface = Color(0xFF2E3238),
    inverseOnSurface = Color(0xFFEFF1F4),
    inversePrimary = Color(0xFFA8C7FA),
    scrim = Color(red = 15, green = 20, blue = 30, alpha = (0.38f * 255).toInt()),
)

internal val DarkColorScheme = darkColorScheme(
    primary = Color(0xFFA8C7FA),
    onPrimary = Color(0xFF062E6F),
    primaryContainer = Color(0xFF0842A0),
    onPrimaryContainer = Color(0xFFD3E3FD),
    secondary = Color(0xFFBBC7DB),
    onSecondary = Color(0xFF253140),
    secondaryContainer = Color(0xFF2A3442),
    onSecondaryContainer = Color(0xFFD7E3F7),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),
    background = Color(0xFF111318),
    onBackground = Color(0xFFE2E2E9),
    surface = Color(0xFF111318),
    onSurface = Color(0xFFE2E2E9),
    surfaceVariant = Color(0xFF33353A),
    onSurfaceVariant = Color(0xFFC4C6D0),
    surfaceContainerLowest = Color(0xFF0C0E12),
    surfaceContainerLow = Color(0xFF191C21),
    surfaceContainer = Color(0xFF1D2025),
    surfaceContainerHigh = Color(0xFF282A2F),
    surfaceContainerHighest = Color(0xFF33353A),
    outline = Color(0xFF8E9099),
    outlineVariant = Color(0xFF3A3D44),
    inverseSurface = Color(0xFFE2E2E9),
    inverseOnSurface = Color(0xFF2E3036),
    inversePrimary = Color(0xFF0B57D0),
    scrim = Color(red = 0, green = 0, blue = 0, alpha = (0.55f * 255).toInt()),
)
