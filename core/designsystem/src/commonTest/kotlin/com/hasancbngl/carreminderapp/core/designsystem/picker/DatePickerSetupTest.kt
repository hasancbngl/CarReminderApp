package com.hasancbngl.carreminderapp.core.designsystem.picker

import assertk.assertThat
import assertk.assertions.isEqualTo
import kotlinx.datetime.LocalDate
import kotlin.test.Test

class DatePickerSetupTest {

    private val mar14 = LocalDate(2027, 3, 14)

    @Test
    fun `no bounds starts at the initial date`() {
        assertThat(datePickerSetup(mar14, null, null)).isEqualTo(DatePickerSetup(mar14, null, null))
    }

    @Test
    fun `initial before the minimum starts at the minimum`() {
        val min = LocalDate(2027, 4, 1)
        assertThat(datePickerSetup(mar14, min, null).start).isEqualTo(min)
    }

    @Test
    fun `initial after the maximum starts at the maximum`() {
        val max = LocalDate(2027, 1, 31)
        assertThat(datePickerSetup(mar14, null, max).start).isEqualTo(max)
    }

    @Test
    fun `initial exactly on a bound is kept`() {
        assertThat(datePickerSetup(mar14, mar14, null).start).isEqualTo(mar14)
        assertThat(datePickerSetup(mar14, null, mar14).start).isEqualTo(mar14)
    }

    @Test
    fun `single-day range starts on that day`() {
        val day = LocalDate(2028, 2, 29)
        assertThat(datePickerSetup(mar14, day, day)).isEqualTo(DatePickerSetup(day, day, day))
    }

    @Test
    fun `inverted range is ignored and the initial date is kept`() {
        val min = LocalDate(2027, 6, 1)
        val max = LocalDate(2027, 5, 1)
        assertThat(datePickerSetup(mar14, min, max)).isEqualTo(DatePickerSetup(mar14, null, null))
    }

    @Test
    fun `range across a year boundary clamps correctly`() {
        val min = LocalDate(2026, 12, 31)
        val max = LocalDate(2027, 1, 1)
        assertThat(datePickerSetup(LocalDate(2026, 6, 1), min, max).start).isEqualTo(min)
        assertThat(datePickerSetup(LocalDate(2027, 6, 1), min, max).start).isEqualTo(max)
    }
}
