package com.hasancbngl.carreminderapp.core.designsystem.theme

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

// Foundations previews: compare side by side with design/system/index.html → Foundations.

@Composable
private fun Swatch(name: String, color: Color, onColor: Color) {
    Surface(color = color, contentColor = onColor, shape = AppTheme.shapes.md, border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)) {
        Box(Modifier.width(150.dp).height(48.dp).padding(8.dp), contentAlignment = Alignment.BottomStart) {
            Text(name, style = MaterialTheme.typography.labelSmall)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ColorRoles() {
    val c = MaterialTheme.colorScheme
    val a = AppTheme.colors
    val roles = listOf(
        Triple("primary", c.primary, c.onPrimary),
        Triple("primaryContainer", c.primaryContainer, c.onPrimaryContainer),
        Triple("secondary", c.secondary, c.onSecondary),
        Triple("secondaryContainer", c.secondaryContainer, c.onSecondaryContainer),
        Triple("error", c.error, c.onError),
        Triple("errorContainer", c.errorContainer, c.onErrorContainer),
        Triple("background", c.background, c.onBackground),
        Triple("surface", c.surface, c.onSurface),
        Triple("onSurfaceVariant", c.onSurfaceVariant, c.surface),
        Triple("surfaceContainerLowest", c.surfaceContainerLowest, c.onSurface),
        Triple("surfaceContainerLow", c.surfaceContainerLow, c.onSurface),
        Triple("surfaceContainer", c.surfaceContainer, c.onSurface),
        Triple("surfaceContainerHigh", c.surfaceContainerHigh, c.onSurface),
        Triple("surfaceContainerHighest", c.surfaceContainerHighest, c.onSurface),
        Triple("outline", c.outline, c.surface),
        Triple("outlineVariant", c.outlineVariant, c.onSurface),
        Triple("inverseSurface", c.inverseSurface, c.inverseOnSurface),
        Triple("inversePrimary", c.inversePrimary, c.inverseSurface),
        Triple("statusOkContainer", a.statusOkContainer, a.statusOkOn),
        Triple("statusSoonContainer", a.statusSoonContainer, a.statusSoonOn),
        Triple("statusSoonAccent", a.statusSoonAccent, c.surface),
        Triple("statusSoonOutline", a.statusSoonOutline, a.statusSoonOn),
        Triple("statusOverContainer", a.statusOverContainer, a.statusOverOn),
        Triple("statusOverAccent", a.statusOverAccent, c.surface),
        Triple("statusOverOutline", a.statusOverOutline, a.statusOverOn),
        Triple("progressTrack", a.progressTrack, c.onSurface),
    )
    Surface(color = MaterialTheme.colorScheme.background) {
        FlowRow(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            roles.forEach { (name, color, on) -> Swatch(name, color, on) }
        }
    }
}

@Preview(name = "Color roles · light", widthDp = 340) @Composable
private fun ColorsLightPreview() = AppTheme(darkTheme = false) { ColorRoles() }

@Preview(name = "Color roles · dark", widthDp = 340) @Composable
private fun ColorsDarkPreview() = AppTheme(darkTheme = true) { ColorRoles() }

@Composable
private fun TypeScale() {
    val t = MaterialTheme.typography
    val a = AppTheme.typography
    val styles = listOf<Pair<String, TextStyle>>(
        "headlineMedium" to t.headlineMedium,
        "headlineSmall" to t.headlineSmall,
        "titleLarge" to t.titleLarge,
        "titleMedium" to t.titleMedium,
        "titleSmall" to t.titleSmall,
        "bodyLarge" to t.bodyLarge,
        "bodyMedium" to t.bodyMedium,
        "bodySmall" to t.bodySmall,
        "labelLarge" to t.labelLarge,
        "labelMedium" to t.labelMedium,
        "labelSmall" to t.labelSmall,
    )
    Surface(color = MaterialTheme.colorScheme.background, contentColor = MaterialTheme.colorScheme.onSurface) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            styles.forEach { (name, style) -> Text("$name · Vehicle inspection", style = style) }
            Text("34 ABC 123", style = a.plate)
            Text("06 KLM 482", style = a.plateTag)
            Text("34 ABC 123", style = a.plateLarge)
            Text("CURRENT KM", style = a.overline)
            Text("ğ Ğ ı İ ş Ş ç Ç ö Ö ü Ü · 9,400 km", style = t.bodyLarge.tabularNums())
        }
    }
}

@Preview(name = "Type scale", widthDp = 400) @Composable
private fun TypeScalePreview() = AppTheme { TypeScale() }

@Preview(name = "Type scale · dark", widthDp = 400) @Composable
private fun TypeScaleDarkPreview() = AppTheme(darkTheme = true) { TypeScale() }

@Composable
private fun ShapeBox(name: String, shape: Shape, elevation: Dp = 0.dp) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Surface(
            shape = shape,
            color = MaterialTheme.colorScheme.surfaceContainerLowest,
            shadowElevation = elevation,
            border = if (elevation == 0.dp) BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant) else null,
        ) { Box(Modifier.size(64.dp)) }
        Text(name, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ShapesAndElevation() {
    val s = AppTheme.shapes
    val e = AppTheme.elevation
    Surface(color = MaterialTheme.colorScheme.background) {
        Column(Modifier.padding(16.dp).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                ShapeBox("xs 4", s.xs)
                ShapeBox("sm 6", s.sm)
                ShapeBox("md 8", s.md)
                ShapeBox("lg 12", s.lg)
                ShapeBox("xl 16", s.xl)
                ShapeBox("xxl 28", s.xxl)
                ShapeBox("full", s.full)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                ShapeBox("elev 0", s.xl, e.level0)
                ShapeBox("elev 1", s.xl, e.level1)
                ShapeBox("elev 2", s.xl, e.level2)
                ShapeBox("elev 3", s.xl, e.level3)
                ShapeBox("elev 4", s.xl, e.level4)
            }
        }
    }
}

@Preview(name = "Shapes & elevation", widthDp = 400) @Composable
private fun ShapesPreview() = AppTheme { ShapesAndElevation() }

@Preview(name = "Shapes & elevation · dark", widthDp = 400) @Composable
private fun ShapesDarkPreview() = AppTheme(darkTheme = true) { ShapesAndElevation() }
