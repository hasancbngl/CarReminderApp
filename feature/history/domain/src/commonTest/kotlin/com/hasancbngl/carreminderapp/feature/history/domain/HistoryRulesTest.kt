package com.hasancbngl.carreminderapp.feature.history.domain

import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import assertk.assertions.isNull
import assertk.assertions.isTrue
import com.hasancbngl.carreminderapp.core.domain.history.HistoryRecord
import com.hasancbngl.carreminderapp.core.domain.history.HistoryType
import kotlinx.datetime.LocalDate
import kotlinx.datetime.Month
import kotlin.test.Test

class HistoryRulesTest {

    private fun record(id: Long, type: HistoryType, date: LocalDate) =
        HistoryRecord(id = id, carId = 1, type = type, date = date, km = null, note = null)

    private val fiat = listOf(
        record(1, HistoryType.OIL_CHANGE, LocalDate(2026, 9, 1)),
        record(2, HistoryType.MTV_JULY, LocalDate(2026, 7, 28)),
        record(3, HistoryType.INSURANCE, LocalDate(2026, 3, 12)),
        record(4, HistoryType.KASKO, LocalDate(2026, 5, 1)),
        record(5, HistoryType.VEHICLE_INSPECTION, LocalDate(2025, 8, 19)),
        record(6, HistoryType.MTV_JANUARY, LocalDate(2026, 1, 25)),
    )

    @Test
    fun allRecordsAreNewestFirstAndGroupedByMonthAcrossYears() {
        val months = groupHistory(fiat, HistoryFilter.ALL)

        assertThat(months.map { it.year to it.month }).containsExactly(
            2026 to Month.SEPTEMBER, 2026 to Month.JULY, 2026 to Month.MAY,
            2026 to Month.MARCH, 2026 to Month.JANUARY, 2025 to Month.AUGUST,
        )
    }

    @Test
    fun theMtvFilterKeepsBothHalvesAsSeparateRecords() {
        val ids = groupHistory(fiat, HistoryFilter.MTV).flatMap { m -> m.records.map { it.id } }

        assertThat(ids).containsExactly(2L, 6L)
    }

    @Test
    fun aFilterWithNoMatchesGivesNoMonths() {
        assertThat(groupHistory(fiat.filter { it.type != HistoryType.INSURANCE }, HistoryFilter.INSURANCE)).isEmpty()
    }

    @Test
    fun sameDayRecordsShowTheOneSavedLastFirstInOneMonth() {
        val day = LocalDate(2026, 12, 1)
        val months = groupHistory(listOf(record(1, HistoryType.KASKO, day), record(9, HistoryType.INSURANCE, day)), HistoryFilter.ALL)

        assertThat(months.single().records.map { it.id }).containsExactly(9L, 1L)
    }

    @Test
    fun everyFilterMatchesExactlyItsTypes() {
        HistoryType.entries.forEach { type ->
            val matching = HistoryFilter.entries.filter { it != HistoryFilter.ALL && it.matches(type) }
            assertThat(matching.size, name = "$type").isEqualTo(1)
            assertThat(HistoryFilter.ALL.matches(type)).isTrue()
        }
    }

    @Test
    fun editValidation() {
        val today = LocalDate(2026, 12, 21)

        assertThat(validateRecordEdit(HistoryType.KASKO, today, null, today).isEmpty).isTrue()
        assertThat(validateRecordEdit(HistoryType.KASKO, LocalDate(2026, 12, 22), null, today).date)
            .isEqualTo(RecordEditError.DateInFuture)
        assertThat(validateRecordEdit(HistoryType.OIL_CHANGE, today, null, today).km).isEqualTo(RecordEditError.OilKmMissing)
        assertThat(validateRecordEdit(HistoryType.OIL_CHANGE, today, 0, today).km).isNull()
    }
}
