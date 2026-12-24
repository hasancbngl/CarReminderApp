package com.hasancbngl.carreminderapp.core.designsystem.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import com.hasancbngl.carreminderapp.core.designsystem.generated.resources.Res
import com.hasancbngl.carreminderapp.core.designsystem.generated.resources.roboto_medium
import com.hasancbngl.carreminderapp.core.designsystem.generated.resources.roboto_mono_medium
import com.hasancbngl.carreminderapp.core.designsystem.generated.resources.roboto_mono_semibold
import com.hasancbngl.carreminderapp.core.designsystem.generated.resources.roboto_regular
import org.jetbrains.compose.resources.Font

/** App-specific text styles (docs.js type table: `AppTypography.*`). */
@Immutable
data class AppTypography(
    /** Plate tag: mono 600 14/20, 0.5 tracking. */
    val plate: TextStyle,
    /** Large plate tag: mono 600 18/26 (`.plate.lg`). */
    val plateTag: TextStyle,
    /** Plate in the top app bar: mono 500 20/28, 0.5 tracking. */
    val plateLarge: TextStyle,
    /** Section headers such as “CURRENT KM”: 500 12/16, 0.6 tracking. Uppercase the text with the Turkish-aware locale. */
    val overline: TextStyle,
)

/** Tabular figures, for km values, days left and dates. */
const val TABULAR_NUMS: String = "tnum"

fun TextStyle.tabularNums(): TextStyle = copy(fontFeatureSettings = TABULAR_NUMS)

@Composable
internal fun robotoFamily(): FontFamily = FontFamily(
    Font(Res.font.roboto_regular, FontWeight.Normal),
    Font(Res.font.roboto_medium, FontWeight.Medium),
)

@Composable
internal fun robotoMonoFamily(): FontFamily = FontFamily(
    Font(Res.font.roboto_mono_medium, FontWeight.Medium),
    Font(Res.font.roboto_mono_semibold, FontWeight.SemiBold),
)

private fun style(
    family: FontFamily,
    weight: FontWeight,
    size: Int,
    lineHeight: Int,
    tracking: TextUnit,
) = TextStyle(
    fontFamily = family,
    fontWeight = weight,
    fontSize = size.sp,
    lineHeight = lineHeight.sp,
    letterSpacing = tracking,
)

@Composable
internal fun appMaterialTypography(): Typography {
    val f = robotoFamily()
    val r = FontWeight.Normal
    val m = FontWeight.Medium
    return Typography(
        displayLarge = style(f, r, 57, 64, (-0.25).sp),
        displayMedium = style(f, r, 45, 52, 0.sp),
        displaySmall = style(f, r, 36, 44, 0.sp),
        headlineLarge = style(f, m, 32, 40, 0.sp),
        headlineMedium = style(f, m, 28, 36, (-0.2).sp),
        headlineSmall = style(f, m, 24, 32, 0.sp),
        titleLarge = style(f, m, 22, 28, 0.sp),
        titleMedium = style(f, m, 16, 24, 0.15.sp),
        titleSmall = style(f, m, 14, 20, 0.1.sp),
        bodyLarge = style(f, r, 16, 24, 0.5.sp),
        bodyMedium = style(f, r, 14, 20, 0.25.sp),
        bodySmall = style(f, r, 13, 18, 0.2.sp),
        labelLarge = style(f, m, 14, 20, 0.1.sp),
        labelMedium = style(f, m, 12, 16, 0.5.sp),
        labelSmall = style(f, m, 11, 16, 0.5.sp),
    )
}

@Composable
internal fun appTypography(): AppTypography {
    val mono = robotoMonoFamily()
    return AppTypography(
        plate = style(mono, FontWeight.SemiBold, 14, 20, 0.5.sp),
        plateTag = style(mono, FontWeight.SemiBold, 18, 26, 0.5.sp),
        plateLarge = style(mono, FontWeight.Medium, 20, 28, 0.5.sp),
        overline = style(robotoFamily(), FontWeight.Medium, 12, 16, 0.6.sp),
    )
}

internal val LocalAppTypography = staticCompositionLocalOf<AppTypography> {
    error("AppTypography is provided by AppTheme")
}
