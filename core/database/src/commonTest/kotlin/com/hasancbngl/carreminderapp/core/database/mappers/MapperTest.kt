package com.hasancbngl.carreminderapp.core.database.mappers

import assertk.assertFailure
import assertk.assertThat
import assertk.assertions.isEqualTo
import com.hasancbngl.carreminderapp.core.database.carEntity
import com.hasancbngl.carreminderapp.core.domain.car.Car
import com.hasancbngl.carreminderapp.core.domain.car.InspectionInterval
import com.hasancbngl.carreminderapp.core.domain.history.HistoryRecord
import com.hasancbngl.carreminderapp.core.domain.history.HistoryType
import com.hasancbngl.carreminderapp.core.domain.km.KmEntry
import kotlinx.datetime.LocalDate
import kotlin.test.Test

class MapperTest {

    private val car = Car(
        id = 7,
        plate = "34 ABC 123",
        name = "Fiat Egea 2021",
        insuranceEndDate = LocalDate(2027, 3, 14),
        kaskoEndDate = LocalDate(2027, 5, 2),
        nextInspectionDate = LocalDate(2027, 8, 20),
        inspectionInterval = InspectionInterval.TWO_YEARS,
        oilChangeIntervalKm = 10_000,
        oilChangeTimeLimitMonths = 12,
        lastOilChangeKm = 84_000,
        lastOilChangeDate = LocalDate(2026, 9, 1),
        isMtvEnabled = true,
        mtvJanuaryPaidYear = 2026,
        mtvJulyPaidYear = 2025,
    )

    @Test
    fun `car round-trips through the entity`() {
        assertThat(car.toCarEntity().toCar()).isEqualTo(car)
    }

    @Test
    fun `every inspection interval round-trips and is stored as years`() {
        InspectionInterval.entries.forEach { interval ->
            val entity = car.copy(inspectionInterval = interval).toCarEntity()
            assertThat(entity.inspectionIntervalYears, name = "$interval").isEqualTo(interval.years)
            assertThat(entity.toCar().inspectionInterval, name = "$interval").isEqualTo(interval)
        }
    }

    @Test
    fun `car optional fields stay null`() {
        val bare = car.copy(
            kaskoEndDate = null,
            oilChangeTimeLimitMonths = null,
            isMtvEnabled = false,
            mtvJanuaryPaidYear = null,
            mtvJulyPaidYear = null,
        )
        assertThat(bare.toCarEntity().toCar()).isEqualTo(bare)
    }

    @Test
    fun `unknown inspection interval in storage fails loudly instead of guessing`() {
        assertFailure { carEntity().copy(inspectionIntervalYears = 3).toCar() }
    }

    @Test
    fun `turkish and emoji text is kept unchanged`() {
        val text = car.copy(plate = "06 İĞŞ 07", name = "Işıl'ın arabası 🚗👨‍👩‍👧‍👦")
        assertThat(text.toCarEntity().toCar()).isEqualTo(text)
    }

    @Test
    fun `km entry round-trips`() {
        val entry = KmEntry(id = 3, carId = 7, km = 89_400, date = LocalDate(2026, 12, 18))
        assertThat(entry.toKmEntryEntity().toKmEntry()).isEqualTo(entry)
    }

    @Test
    fun `every history type round-trips and is stored by name`() {
        HistoryType.entries.forEach { type ->
            val record = HistoryRecord(
                id = 1, carId = 7, type = type, date = LocalDate(2026, 12, 18), km = 94_100, note = "Garaj 🔧",
            )
            val entity = record.toHistoryRecordEntity()
            assertThat(entity.type, name = "$type").isEqualTo(type.name)
            assertThat(entity.toHistoryRecord(), name = "$type").isEqualTo(record)
        }
    }

    @Test
    fun `history record without km and note keeps nulls`() {
        val record = HistoryRecord(
            carId = 7, type = HistoryType.MTV_JULY, date = LocalDate(2026, 7, 31), km = null, note = null,
        )
        assertThat(record.toHistoryRecordEntity().toHistoryRecord()).isEqualTo(record)
    }

    @Test
    fun `stored type names are the stable contract with the database`() {
        // Renaming an enum constant breaks reading existing rows; this pins the stored values.
        assertThat(HistoryType.entries.map { it.name }).isEqualTo(
            listOf("INSURANCE", "KASKO", "VEHICLE_INSPECTION", "OIL_CHANGE", "MTV_JANUARY", "MTV_JULY"),
        )
    }
}
