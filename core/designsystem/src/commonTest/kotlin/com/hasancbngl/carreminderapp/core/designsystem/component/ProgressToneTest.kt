package com.hasancbngl.carreminderapp.core.designsystem.component

import assertk.assertThat
import assertk.assertions.isEqualTo
import kotlin.test.Test

class ProgressToneTest {

    @Test
    fun `below 90 percent is normal`() {
        listOf(0f, 0.45f, 0.9f.nextDown()).forEach { f ->
            assertThat(progressToneFor(f), name = "fraction=$f").isEqualTo(ProgressTone.Normal)
        }
    }

    @Test
    fun `exactly 90 percent turns amber`() {
        assertThat(progressToneFor(0.9f)).isEqualTo(ProgressTone.DueSoon)
    }

    @Test
    fun `90 percent reached through km division turns amber`() {
        // 9,000 of 10,000 km: the km alert fires here, so the bar must already be amber.
        assertThat(progressToneFor(9_000f / 10_000f)).isEqualTo(ProgressTone.DueSoon)
    }

    @Test
    fun `just under 100 percent stays amber`() {
        assertThat(progressToneFor(1f.nextDown())).isEqualTo(ProgressTone.DueSoon)
    }

    @Test
    fun `100 percent and beyond is red`() {
        listOf(1f, 1.025f, Float.POSITIVE_INFINITY).forEach { f ->
            assertThat(progressToneFor(f), name = "fraction=$f").isEqualTo(ProgressTone.Overdue)
        }
    }

    @Test
    fun `negative and NaN fractions are normal`() {
        listOf(-0.5f, Float.NEGATIVE_INFINITY, Float.NaN).forEach { f ->
            assertThat(progressToneFor(f), name = "fraction=$f").isEqualTo(ProgressTone.Normal)
        }
    }

    @Test
    fun `fill keeps in-range fractions unchanged`() {
        assertThat(progressFillFor(0.45f)).isEqualTo(0.45f)
    }

    @Test
    fun `fill is clamped to the bar`() {
        mapOf(
            1.025f to 1f,
            Float.POSITIVE_INFINITY to 1f,
            -0.5f to 0f,
            Float.NEGATIVE_INFINITY to 0f,
        ).forEach { (input, expected) ->
            assertThat(progressFillFor(input), name = "fraction=$input").isEqualTo(expected)
        }
    }

    @Test
    fun `NaN fill draws an empty bar`() {
        assertThat(progressFillFor(Float.NaN)).isEqualTo(0f)
    }
}

private fun Float.nextDown(): Float = Float.fromBits(toRawBits() - 1)
