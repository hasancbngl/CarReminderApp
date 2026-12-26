package com.hasancbngl.carreminderapp.core.database.mappers

import com.hasancbngl.carreminderapp.core.database.entity.CarEntity
import com.hasancbngl.carreminderapp.core.domain.car.Car
import com.hasancbngl.carreminderapp.core.domain.car.InspectionInterval

fun CarEntity.toCar(): Car = Car(
    id = id,
    plate = plate,
    name = name,
    insuranceEndDate = insuranceEndDate,
    kaskoEndDate = kaskoEndDate,
    nextInspectionDate = nextInspectionDate,
    inspectionInterval = inspectionIntervalFromYears(inspectionIntervalYears),
    oilChangeIntervalKm = oilChangeIntervalKm,
    oilChangeTimeLimitMonths = oilChangeTimeLimitMonths,
    lastOilChangeKm = lastOilChangeKm,
    lastOilChangeDate = lastOilChangeDate,
    isMtvEnabled = isMtvEnabled,
    mtvJanuaryPaidYear = mtvJanuaryPaidYear,
    mtvJulyPaidYear = mtvJulyPaidYear,
)

fun Car.toCarEntity(): CarEntity = CarEntity(
    id = id,
    plate = plate,
    name = name,
    insuranceEndDate = insuranceEndDate,
    kaskoEndDate = kaskoEndDate,
    nextInspectionDate = nextInspectionDate,
    inspectionIntervalYears = inspectionInterval.years,
    oilChangeIntervalKm = oilChangeIntervalKm,
    oilChangeTimeLimitMonths = oilChangeTimeLimitMonths,
    lastOilChangeKm = lastOilChangeKm,
    lastOilChangeDate = lastOilChangeDate,
    isMtvEnabled = isMtvEnabled,
    mtvJanuaryPaidYear = mtvJanuaryPaidYear,
    mtvJulyPaidYear = mtvJulyPaidYear,
)

private fun inspectionIntervalFromYears(years: Int): InspectionInterval =
    InspectionInterval.entries.firstOrNull { it.years == years }
        ?: error("Unknown vehicle inspection interval: $years years")
