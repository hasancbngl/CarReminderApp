package com.hasancbngl.carreminderapp.core.domain.tracking

import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isFalse
import assertk.assertions.isTrue
import kotlinx.datetime.LocalDate
import kotlin.test.Test

class MtvDatesTest {

    @Test
    fun nextMtvDateIsTheFirstHalfOnOrAfterTheDay() {
        val cases = mapOf(
            LocalDate(2027, 1, 1) to LocalDate(2027, 1, 31),
            LocalDate(2027, 1, 31) to LocalDate(2027, 1, 31),
            LocalDate(2027, 2, 1) to LocalDate(2027, 7, 31),
            LocalDate(2027, 7, 31) to LocalDate(2027, 7, 31),
            LocalDate(2027, 8, 1) to LocalDate(2028, 1, 31),
            LocalDate(2026, 12, 31) to LocalDate(2027, 1, 31),
        )
        cases.forEach { (from, expected) ->
            assertThat(nextMtvDate(from), name = "$from").isEqualTo(expected)
        }
    }

    @Test
    fun theHalfAfterAPaidHalfAlternatesAndCrossesTheYear() {
        assertThat(mtvDateAfter(LocalDate(2027, 1, 31))).isEqualTo(LocalDate(2027, 7, 31))
        assertThat(mtvDateAfter(LocalDate(2027, 7, 31))).isEqualTo(LocalDate(2028, 1, 31))
    }

    @Test
    fun januaryAndJulyHalvesAreTellApart() {
        assertThat(isJanuaryMtv(LocalDate(2027, 1, 31))).isTrue()
        assertThat(isJanuaryMtv(LocalDate(2027, 7, 31))).isFalse()
    }
}
