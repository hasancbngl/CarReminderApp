package com.hasancbngl.carreminderapp.core.domain.tracking

import com.hasancbngl.carreminderapp.core.domain.car.Car
import com.hasancbngl.carreminderapp.core.domain.history.HistoryType
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalDate
import kotlinx.datetime.plus

/**
 * The car after [type] is marked done on [doneDate]:
 * - insurance and kasko: due date moves forward 1 year
 * - vehicle inspection: done date + interval (1 or 2 years)
 * - MTV: the next half (31 January ↔ 31 July)
 * - oil change: last oil change km and date reset to [km] and [doneDate]
 *
 * An item the car does not have (kasko without an end date, MTV switched off, oil without a
 * km) leaves the car unchanged.
 */
fun Car.markedDone(type: TrackedItemType, doneDate: LocalDate, km: Int?): Car = when (type) {
    TrackedItemType.INSURANCE -> copy(insuranceEndDate = insuranceEndDate.plus(DatePeriod(years = 1)))
    TrackedItemType.KASKO -> copy(kaskoEndDate = kaskoEndDate?.plus(DatePeriod(years = 1)))
    TrackedItemType.VEHICLE_INSPECTION ->
        copy(nextInspectionDate = doneDate.plus(DatePeriod(years = inspectionInterval.years)))
    TrackedItemType.MTV -> mtvDueDate(this)?.let { copy(mtvNextDueDate = mtvDateAfter(it)) } ?: this
    TrackedItemType.OIL_CHANGE ->
        if (km == null) this else copy(lastOilChangeKm = km, lastOilChangeDate = doneDate)
}

/** The history type a mark-done of [type] is saved as; MTV depends on the half that was due. */
fun historyTypeFor(type: TrackedItemType, car: Car): HistoryType = when (type) {
    TrackedItemType.INSURANCE -> HistoryType.INSURANCE
    TrackedItemType.KASKO -> HistoryType.KASKO
    TrackedItemType.VEHICLE_INSPECTION -> HistoryType.VEHICLE_INSPECTION
    TrackedItemType.OIL_CHANGE -> HistoryType.OIL_CHANGE
    TrackedItemType.MTV ->
        if (mtvDueDate(car)?.let(::isJanuaryMtv) != false) HistoryType.MTV_JANUARY else HistoryType.MTV_JULY
}
