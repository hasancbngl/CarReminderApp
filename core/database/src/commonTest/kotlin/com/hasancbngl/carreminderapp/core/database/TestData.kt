package com.hasancbngl.carreminderapp.core.database

import com.hasancbngl.carreminderapp.core.database.entity.CarEntity
import com.hasancbngl.carreminderapp.core.database.entity.HistoryRecordEntity
import com.hasancbngl.carreminderapp.core.database.entity.KmEntryEntity
import com.hasancbngl.carreminderapp.core.domain.car.Car
import com.hasancbngl.carreminderapp.core.domain.car.InspectionInterval
import kotlinx.datetime.LocalDate

fun carEntity(
    plate: String = "34 ABC 123",
    name: String = "Fiat Egea 2021",
) = CarEntity(
    plate = plate,
    name = name,
    insuranceEndDate = LocalDate(2027, 3, 14),
    kaskoEndDate = LocalDate(2027, 5, 2),
    nextInspectionDate = LocalDate(2027, 8, 20),
    inspectionIntervalYears = 2,
    oilChangeIntervalKm = 10_000,
    oilChangeTimeLimitMonths = 12,
    lastOilChangeKm = 84_000,
    lastOilChangeDate = LocalDate(2026, 9, 1),
    isMtvEnabled = true,
    mtvJanuaryPaidYear = null,
    mtvJulyPaidYear = 2026,
)

fun kmEntryEntity(carId: Long, km: Int, date: LocalDate) =
    KmEntryEntity(carId = carId, km = km, date = date)

fun historyRecordEntity(carId: Long, date: LocalDate, type: String = "INSURANCE", note: String? = null) =
    HistoryRecordEntity(carId = carId, type = type, date = date, km = null, note = note)

fun car(plate: String = "34 ABC 123") = Car(
    plate = plate,
    name = "Fiat Egea 2021",
    insuranceEndDate = LocalDate(2027, 3, 14),
    kaskoEndDate = null,
    nextInspectionDate = LocalDate(2027, 8, 20),
    inspectionInterval = InspectionInterval.ONE_YEAR,
    oilChangeIntervalKm = 10_000,
    oilChangeTimeLimitMonths = null,
    lastOilChangeKm = 84_000,
    lastOilChangeDate = LocalDate(2026, 9, 1),
    isMtvEnabled = true,
)
