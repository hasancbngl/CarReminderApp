package com.hasancbngl.carreminderapp.core.database.converter

import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isLessThan
import kotlinx.datetime.LocalDate
import kotlin.test.Test

class LocalDateConverterTest {

    @Test
    fun epochStartIsDayZero() {
        assertThat(LocalDateConverter.toEpochDays(LocalDate(1970, 1, 1))).isEqualTo(0L)
    }

    @Test
    fun datesBefore1970AreNegativeAndRoundTrip() {
        val date = LocalDate(1969, 12, 31)
        assertThat(LocalDateConverter.toEpochDays(date)).isEqualTo(-1L)
        assertThat(LocalDateConverter.fromEpochDays(-1L)).isEqualTo(date)
    }

    @Test
    fun edgeDatesRoundTrip() {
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
    fun storedValuesKeepDateOrderSoSqlOrderBySortsByDate() {
        val dec31 = LocalDateConverter.toEpochDays(LocalDate(2026, 12, 31))
        val jan1 = LocalDateConverter.toEpochDays(LocalDate(2027, 1, 1))
        assertThat(dec31).isLessThan(jan1)
        assertThat(jan1 - dec31).isEqualTo(1L)
    }
}
