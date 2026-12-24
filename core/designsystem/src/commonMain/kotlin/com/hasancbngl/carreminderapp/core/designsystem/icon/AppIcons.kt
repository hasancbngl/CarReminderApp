package com.hasancbngl.carreminderapp.core.designsystem.icon

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.VectorPath
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp

/**
 * The app's line icons, converted 1:1 from the `<symbol>` set in design/system/index.html:
 * 24 dp grid, 1.8 stroke, round caps and joins, no fill. Tint comes from `Icon`
 * (onSurfaceVariant by default, the status `on*` colour inside a status circle).
 */
object AppIcons {
    val Car: ImageVector by lazy {
        lineIcon(
            "Car",
            "M5 17h14M5 17v2M19 17v2M3 13l2-6a2 2 0 0 1 1.9-1.4h10.2A2 2 0 0 1 19 7l2 6v4H3z",
            circle(7.5f, 13.5f, 1f),
            circle(16.5f, 13.5f, 1f),
        )
    }
    val Gear: ImageVector by lazy {
        lineIcon(
            "Gear",
            circle(12f, 12f, 3f),
            "M19.4 15a1.7 1.7 0 0 0 .3 1.8l.1.1a2 2 0 1 1-2.8 2.8l-.1-.1a1.7 1.7 0 0 0-1.8-.3 1.7 1.7 0 0 0-1 1.5V21a2 2 0 1 1-4 0v-.1a1.7 1.7 0 0 0-1.1-1.5 1.7 1.7 0 0 0-1.8.3l-.1.1a2 2 0 1 1-2.8-2.8l.1-.1a1.7 1.7 0 0 0 .3-1.8 1.7 1.7 0 0 0-1.5-1H3a2 2 0 1 1 0-4h.1a1.7 1.7 0 0 0 1.5-1.1 1.7 1.7 0 0 0-.3-1.8l-.1-.1a2 2 0 1 1 2.8-2.8l.1.1a1.7 1.7 0 0 0 1.8.3H9a1.7 1.7 0 0 0 1-1.5V3a2 2 0 1 1 4 0v.1a1.7 1.7 0 0 0 1 1.5 1.7 1.7 0 0 0 1.8-.3l.1-.1a2 2 0 1 1 2.8 2.8l-.1.1a1.7 1.7 0 0 0-.3 1.8V9a1.7 1.7 0 0 0 1.5 1H21a2 2 0 1 1 0 4h-.1a1.7 1.7 0 0 0-1.5 1z",
        )
    }
    val Drop: ImageVector by lazy {
        lineIcon("Drop", "M12 3c3.5 4.5 6 7.6 6 10.5a6 6 0 0 1-12 0C6 10.6 8.5 7.5 12 3z")
    }
    val Shield: ImageVector by lazy {
        lineIcon("Shield", "M12 3l7 3v6c0 4.5-3 7.5-7 9-4-1.5-7-4.5-7-9V6l7-3z")
    }
    val ShieldPlus: ImageVector by lazy {
        lineIcon("ShieldPlus", "M12 3l7 3v6c0 4.5-3 7.5-7 9-4-1.5-7-4.5-7-9V6l7-3z", "M12 9v6M9 12h6")
    }
    val Clip: ImageVector by lazy {
        lineIcon(
            "Clip",
            "M9 3h6v3H9z",
            "M7 4.5H6a1 1 0 0 0-1 1V20a1 1 0 0 0 1 1h12a1 1 0 0 0 1-1V5.5a1 1 0 0 0-1-1h-1",
            "M9 14l2 2 4-4",
        )
    }
    val Receipt: ImageVector by lazy {
        lineIcon("Receipt", "M6 3h12v18l-3-2-3 2-3-2-3 2z", "M9 8h6M9 12h6")
    }
    val History: ImageVector by lazy {
        lineIcon("History", "M3 12a9 9 0 1 0 3-6.7", "M3 4v4h4", "M12 7v5l3 2")
    }
    val Edit: ImageVector by lazy {
        lineIcon("Edit", "M4 20h4L19 9l-4-4L4 16z", "M13.5 6.5l4 4")
    }
    val ArrowBack: ImageVector by lazy {
        lineIcon("ArrowBack", "M20 12H5M11 18l-6-6 6-6")
    }
    val Chevron: ImageVector by lazy {
        lineIcon("Chevron", "M9 6l6 6-6 6")
    }
    val Plus: ImageVector by lazy {
        lineIcon("Plus", "M12 5v14M5 12h14")
    }
    val Calendar: ImageVector by lazy {
        lineIcon(
            "Calendar",
            "M5 5h14a2 2 0 0 1 2 2v12a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2V7a2 2 0 0 1 2-2z",
            "M3 10h18M8 3v4M16 3v4",
        )
    }
    val Check: ImageVector by lazy {
        lineIcon("Check", "M5 12l5 5 9-10")
    }
    val Info: ImageVector by lazy {
        lineIcon("Info", circle(12f, 12f, 9f), "M12 11v5M12 8h.01")
    }
    val Alert: ImageVector by lazy {
        lineIcon("Alert", circle(12f, 12f, 9f), "M12 7v6M12 16.5h.01")
    }
    val Close: ImageVector by lazy {
        lineIcon("Close", "M6 6l12 12M18 6L6 18")
    }
    val Trash: ImageVector by lazy {
        lineIcon("Trash", "M4 7h16M10 11v6M14 11v6M6 7l1 13h10l1-13M9 7V4h6v3")
    }
    val More: ImageVector by lazy {
        lineIcon("More", circle(12f, 5f, 1f), circle(12f, 12f, 1f), circle(12f, 19f, 1f))
    }
    val Gauge: ImageVector by lazy {
        lineIcon("Gauge", "M12 14l4-4", "M4.5 18a9 9 0 1 1 15 0")
    }
    val Bell: ImageVector by lazy {
        lineIcon("Bell", "M6 16V11a6 6 0 1 1 12 0v5l1.5 2h-15z", "M10 20.5a2 2 0 0 0 4 0")
    }
    val Globe: ImageVector by lazy {
        lineIcon(
            "Globe",
            circle(12f, 12f, 9f),
            "M3 12h18M12 3c2.5 3 2.5 15 0 18M12 3c-2.5 3-2.5 15 0 18",
        )
    }
    val Clock: ImageVector by lazy {
        lineIcon("Clock", circle(12f, 12f, 9f), "M12 7v5l3 2")
    }
    val Note: ImageVector by lazy {
        lineIcon("Note", "M5 4h14v16H5z", "M9 9h6M9 13h6M9 17h3")
    }
    val Tool: ImageVector by lazy {
        lineIcon(
            "Tool",
            "M14.5 6.5a4 4 0 0 0-5.3 5.3L4 17l3 3 5.2-5.2a4 4 0 0 0 5.3-5.3l-2.5 2.5-2.5-.5-.5-2.5z",
        )
    }

    /** Every icon, in the order of the design's icon grid. Used by the gallery preview and tests. */
    internal val all: List<ImageVector>
        get() = listOf(
            Car, Shield, ShieldPlus, Clip, Drop, Receipt, Gauge, History, Edit, Trash, Gear, Bell,
            Globe, Clock, Calendar, Plus, Check, Close, ArrowBack, Chevron, More, Info, Alert, Note, Tool,
        )
}

/** SVG `<circle>` as path data (two half arcs). */
private fun circle(cx: Float, cy: Float, r: Float): String =
    "M${cx - r} ${cy}a$r $r 0 1 0 ${2 * r} 0a$r $r 0 1 0 ${-2 * r} 0"

/**
 * The same icon drawn with a different stroke width. The empty-state art draws its
 * 44 dp icon at stroke 1.5 (`.empty .art .ic`).
 */
internal fun ImageVector.withStroke(strokeWidth: Float): ImageVector =
    ImageVector.Builder(
        name = name,
        defaultWidth = defaultWidth,
        defaultHeight = defaultHeight,
        viewportWidth = viewportWidth,
        viewportHeight = viewportHeight,
    ).apply {
        root.iterator().forEach { node ->
            val path = node as? VectorPath ?: return@forEach
            addPath(
                pathData = path.pathData,
                fill = path.fill,
                stroke = path.stroke,
                strokeLineWidth = strokeWidth,
                strokeLineCap = path.strokeLineCap,
                strokeLineJoin = path.strokeLineJoin,
            )
        }
    }.build()

private fun lineIcon(name: String, vararg paths: String): ImageVector =
    ImageVector.Builder(
        name = "AppIcons.$name",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply {
        paths.forEach { d ->
            addPath(
                pathData = addPathNodes(d),
                fill = null,
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
        }
    }.build()
