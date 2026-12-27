package com.hasancbngl.carreminderapp.core.domain.tracking

import com.hasancbngl.carreminderapp.core.domain.car.Car
import com.hasancbngl.carreminderapp.core.domain.car.CarWithKm
import com.hasancbngl.carreminderapp.core.domain.car.InspectionInterval
import com.hasancbngl.carreminderapp.core.domain.km.KmEntry
import kotlinx.datetime.LocalDate

/** "Today" of the design prototype. */
val TODAY = LocalDate(2026, 12, 21)

fun day(offset: Int): LocalDate = LocalDate.fromEpochDays(TODAY.toEpochDays() + offset)

fun fiat() = Car(
    id = 1,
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
    mtvNextDueDate = LocalDate(2027, 1, 31),
)

fun entry(date: LocalDate, km: Int, id: Long = 0) = KmEntry(id = id, carId = 1, km = km, date = date)

/** Fiat Egea from the prototype's "mixed" scenario. */
fun fiatEntries() = listOf(
    entry(LocalDate(2026, 12, 18), 93_400),
    entry(LocalDate(2026, 11, 21), 91_900),
    entry(LocalDate(2026, 9, 1), 84_000),
)

fun withKm(car: Car, entries: List<KmEntry>) = CarWithKm(car, entries)
