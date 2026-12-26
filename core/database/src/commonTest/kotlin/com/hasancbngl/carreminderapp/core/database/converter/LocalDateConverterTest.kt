package com.hasancbngl.carreminderapp.core.database.converter

import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isLessThan
import kotlinx.datetime.LocalDate
import kotlin.test.Test

class LocalDateConverterTest {

    @Test
    fun `epoch start is day zero`() {
        assertThat(LocalDateConverter.toEpochDays(LocalDate(1970, 1, 1))).isEqualTo(0L)
    }

    @Test
    fun `dates before 1970 are negative and round-trip`() {
        val date = LocalDate(1969, 12, 31)
        assertThat(LocalDateConverter.toEpochDays(date)).isEqualTo(-1L)
        assertThat(LocalDateConverter.fromEpochDays(-1L)).isEqualTo(date)
    }

    @Test
    fun `edge dates round-trip`() {
        listOf(
            LocalDate(2028, 2, 29), // leap day
            LocalDate(2026, 12, 31), // year end
            LocalDate(2027, 1, 1), // year start
            LocalDate(9999, 12, 31), // far future
        ).forEach { date ->
            val stored = LocalDateConverter.toEpochDays(date)
            assertThat(LocalDateConverter.fromEpochDays(stored), name = "date=$date").isEqualTo(date)
        }
    }

    @Test
    fun `stored values keep date order so SQL ORDER BY sorts by date`() {
        val dec31 = LocalDateConverter.toEpochDays(LocalDate(2026, 12, 31))
        val jan1 = LocalDateConverter.toEpochDays(LocalDate(2027, 1, 1))
        assertThat(dec31).isLessThan(jan1)
        assertThat(jan1 - dec31).isEqualTo(1L)
    }
}
