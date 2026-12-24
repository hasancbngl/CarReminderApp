package com.hasancbngl.carreminderapp.core.designsystem.picker

import assertk.assertThat
import assertk.assertions.isEqualTo
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import platform.Foundation.NSTimeZone
import platform.Foundation.timeZoneWithName
import kotlin.test.Test

class PickerConversionsTest {

    private fun calendarIn(zone: String) = pickerCalendar(requireNotNull(NSTimeZone.timeZoneWithName(zone)))

    @Test
    fun `dates round-trip through NSDate`() {
        val calendar = calendarIn("Europe/Istanbul")
        listOf(
            LocalDate(2027, 3, 14),
            LocalDate(2028, 2, 29),
            LocalDate(2026, 12, 31),
            LocalDate(2027, 1, 1),
        ).forEach { date ->
            assertThat(date.toNSDate(calendar).toLocalDate(calendar), name = "date=$date").isEqualTo(date)
        }
    }

    @Test
    fun `day whose midnight does not exist still round-trips`() {
        // São Paulo skipped 00:00–01:00 on 4 Nov 2018 (DST started at midnight).
        val calendar = calendarIn("America/Sao_Paulo")
        val date = LocalDate(2018, 11, 4)
        assertThat(date.toNSDate(calendar).toLocalDate(calendar)).isEqualTo(date)
    }

    @Test
    fun `far east and far west zones keep the same calendar day`() {
        val date = LocalDate(2027, 7, 31)
        listOf("Pacific/Kiritimati", "Pacific/Pago_Pago").forEach { zone ->
            val calendar = calendarIn(zone)
            assertThat(date.toNSDate(calendar).toLocalDate(calendar), name = "zone=$zone").isEqualTo(date)
        }
    }

    @Test
    fun `times round-trip through NSDate`() {
        val calendar = calendarIn("Europe/Istanbul")
        listOf(LocalTime(0, 0), LocalTime(10, 0), LocalTime(23, 59)).forEach { time ->
            assertThat(time.toNSDate(calendar).toLocalTime(calendar), name = "time=$time").isEqualTo(time)
        }
    }

    @Test
    fun `time in an hour that a DST change skips still round-trips`() {
        // 02:30 doesn't exist in Berlin on DST start days; the fixed reference day avoids them.
        val calendar = calendarIn("Europe/Berlin")
        val time = LocalTime(2, 30)
        assertThat(time.toNSDate(calendar).toLocalTime(calendar)).isEqualTo(time)
    }
}
