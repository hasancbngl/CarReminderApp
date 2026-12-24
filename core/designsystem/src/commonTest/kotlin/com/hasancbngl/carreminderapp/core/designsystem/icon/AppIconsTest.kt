package com.hasancbngl.carreminderapp.core.designsystem.icon

import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.VectorGroup
import androidx.compose.ui.graphics.vector.VectorPath
import androidx.compose.ui.unit.dp
import assertk.all
import assertk.assertThat
import assertk.assertions.hasSize
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import assertk.assertions.isNotEmpty
import assertk.assertions.isNull
import assertk.assertions.isSameInstanceAs
import kotlin.test.Test

class AppIconsTest {

    private fun ImageVector.paths(): List<VectorPath> =
        root.iterator().asSequence().map { it as VectorPath }.toList()

    @Test
    fun `each tracked item uses the icon from the design`() {
        val expected = mapOf(
            TrackedItemKind.Insurance to AppIcons.Shield,
            TrackedItemKind.Kasko to AppIcons.ShieldPlus,
            TrackedItemKind.Inspection to AppIcons.Clip,
            TrackedItemKind.Oil to AppIcons.Drop,
            TrackedItemKind.Mtv to AppIcons.Receipt,
        )
        TrackedItemKind.entries.forEach { kind ->
            assertThat(kind.icon, name = "kind=$kind").isSameInstanceAs(expected.getValue(kind))
        }
    }

    @Test
    fun `gallery lists all 25 design icons without duplicates`() {
        assertThat(AppIcons.all).hasSize(25)
        assertThat(AppIcons.all.toSet()).hasSize(25)
    }

    @Test
    fun `every icon is a 24 dp line icon with parsed stroke-only paths`() {
        AppIcons.all.forEach { icon ->
            assertThat(icon.defaultWidth, name = icon.name).isEqualTo(24.dp)
            assertThat(icon.viewportWidth, name = icon.name).isEqualTo(24f)
            assertThat(icon.viewportHeight, name = icon.name).isEqualTo(24f)
            val paths = icon.paths()
            assertThat(paths, name = icon.name).isNotEmpty()
            paths.forEach { path ->
                assertThat(path.pathData, name = icon.name).isNotEmpty()
                assertThat(path.fill, name = icon.name).isNull()
                assertThat(path.strokeLineWidth, name = icon.name).isEqualTo(1.8f)
                assertThat(path.strokeLineCap, name = icon.name).isEqualTo(StrokeCap.Round)
                assertThat(path.strokeLineJoin, name = icon.name).isEqualTo(StrokeJoin.Round)
            }
        }
    }

    @Test
    fun `circles from the svg become closed arc paths`() {
        // Info = circle r9 + "i" stroke. The circle must be two arcs, not a dropped shape.
        val circle = AppIcons.Info.paths().first()
        assertThat(circle.pathData, name = "Info circle").hasSize(3)
        // A flat group (no nested groups) keeps tinting predictable.
        assertThat(AppIcons.Info.root.iterator().asSequence().filterIsInstance<VectorGroup>().toList()).isEmpty()
    }

    @Test
    fun `withStroke changes only the stroke width and leaves the original untouched`() {
        val original = AppIcons.Car
        val thin = original.withStroke(1.5f)
        val before = original.paths()
        val after = thin.paths()
        assertThat(thin.name).isEqualTo(original.name)
        assertThat(after.map { it.pathData }).isEqualTo(before.map { it.pathData })
        after.forEach { path ->
            assertThat(path.strokeLineWidth).isEqualTo(1.5f)
            assertThat(path.strokeLineCap).isEqualTo(StrokeCap.Round)
            assertThat(path.strokeLineJoin).isEqualTo(StrokeJoin.Round)
            assertThat(path.fill).isNull()
        }
        assertThat(original.paths().map { it.strokeLineWidth }.distinct()).isEqualTo(listOf(1.8f))
    }
}
