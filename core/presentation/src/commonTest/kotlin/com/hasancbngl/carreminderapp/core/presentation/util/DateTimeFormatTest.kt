package com.hasancbngl.carreminderapp.core.presentation.util

import assertk.assertFailure
import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isInstanceOf
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import kotlin.test.Test

class DateTimeFormatTest {

    private val english = listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")
    private val turkishLong = listOf(
        "Ocak", "Şubat", "Mart", "Nisan", "Mayıs", "Haziran",
        "Temmuz", "Ağustos", "Eylül", "Ekim", "Kasım", "Aralık",
    )

    @Test
    fun `spec sample formats as day month year`() {
        assertThat(formatDate(LocalDate(2027, 3, 14), english)).isEqualTo("14 Mar 2027")
    }

    @Test
    fun `single digit days have no leading zero`() {
        assertThat(formatDate(LocalDate(2027, 5, 2), english)).isEqualTo("2 May 2027")
        assertThat(formatDate(LocalDate(2027, 1, 9), english)).isEqualTo("9 Jan 2027")
    }

    @Test
    fun `every month uses its own name including the first and last index`() {
        (1..12).forEach { month ->
            assertThat(formatDate(LocalDate(2027, month, 10), english), name = "month=$month")
                .isEqualTo("10 ${english[month - 1]} 2027")
        }
        assertThat(formatDate(LocalDate(2026, 12, 31), english)).isEqualTo("31 Dec 2026")
    }

    @Test
    fun `leap day is formatted`() {
        assertThat(formatDate(LocalDate(2028, 2, 29), english)).isEqualTo("29 Feb 2028")
    }

    @Test
    fun `years print without padding or sign`() {
        assertThat(formatDate(LocalDate(999, 7, 1), english)).isEqualTo("1 Jul 999")
        assertThat(formatDate(LocalDate(9999, 12, 31), english)).isEqualTo("31 Dec 9999")
    }

    @Test
    fun `turkish month names pass through unchanged`() {
        assertThat(formatDate(LocalDate(2027, 3, 14), turkishLong)).isEqualTo("14 Mart 2027")
        assertThat(formatDate(LocalDate(2027, 2, 1), turkishLong)).isEqualTo("1 Şubat 2027")
        assertThat(formatDate(LocalDate(2027, 8, 30), turkishLong)).isEqualTo("30 Ağustos 2027")
        assertThat(formatDate(LocalDate(2027, 11, 5), turkishLong)).isEqualTo("5 Kasım 2027")
    }

    @Test
    fun `month list of the wrong size is rejected instead of misnaming months`() {
        assertFailure { formatDate(LocalDate(2027, 3, 14), english.dropLast(1)) }
            .isInstanceOf<IllegalArgumentException>()
        assertFailure { formatDate(LocalDate(2027, 3, 14), english + "Extra") }
            .isInstanceOf<IllegalArgumentException>()
    }

    @Test
    fun `time is zero padded 24 hour`() {
        mapOf(
            LocalTime(0, 0) to "00:00",
            LocalTime(9, 5) to "09:05",
            LocalTime(10, 0) to "10:00",
            LocalTime(23, 59) to "23:59",
        ).forEach { (time, expected) ->
            assertThat(formatTime(time), name = "$time").isEqualTo(expected)
        }
    }

    @Test
    fun `seconds and nanoseconds are not shown`() {
        assertThat(formatTime(LocalTime(10, 0, 59, 999_999_999))).isEqualTo("10:00")
    }

    @Test
    fun `month headers and day-month dates use the given names`() {
        assertThat(formatMonthYear(LocalDate(2026, 12, 18), turkishLong)).isEqualTo("Aralık 2026")
        assertThat(formatDayMonth(LocalDate(2027, 1, 9), english)).isEqualTo("9 Jan")
    }
}
