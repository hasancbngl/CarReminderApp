package com.hasancbngl.carreminderapp.core.designsystem.picker

import assertk.assertThat
import assertk.assertions.isEqualTo
import kotlin.time.Instant
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.test.Test

class AndroidPickerConversionsTest {

    @Test
    fun `months map to the 0-based DatePicker index and back`() {
        mapOf(LocalDate(2027, 1, 31) to 0, LocalDate(2027, 12, 1) to 11).forEach { (date, index) ->
            assertThat(date.toPickerMonthIndex(), name = "date=$date").isEqualTo(index)
            assertThat(fromPickerDate(date.year, index, date.day), name = "date=$date").isEqualTo(date)
        }
    }

    @Test
    fun `picker leap day becomes 29 February`() {
        assertThat(fromPickerDate(2028, 1, 29)).isEqualTo(LocalDate(2028, 2, 29))
    }

    @Test
    fun `bound millis fall on the same day even when midnight is skipped`() {
        // São Paulo skipped 00:00–01:00 on 4 Nov 2018.
        val zone = TimeZone.of("America/Sao_Paulo")
        val date = LocalDate(2018, 11, 4)
        val millis = date.toPickerMillis(zone)
        assertThat(Instant.fromEpochMilliseconds(millis).toLocalDateTime(zone).date).isEqualTo(date)
    }
}
