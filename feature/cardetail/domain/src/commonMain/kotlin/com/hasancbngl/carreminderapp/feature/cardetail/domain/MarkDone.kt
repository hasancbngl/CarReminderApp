package com.hasancbngl.carreminderapp.feature.cardetail.domain

import com.hasancbngl.carreminderapp.core.domain.car.Car
import com.hasancbngl.carreminderapp.core.domain.history.HistoryRecord
import com.hasancbngl.carreminderapp.core.domain.tracking.TrackedItemType
import com.hasancbngl.carreminderapp.core.domain.tracking.historyTypeFor
import com.hasancbngl.carreminderapp.core.domain.tracking.markedDone
import com.hasancbngl.carreminderapp.core.domain.util.Error
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalDate
import kotlinx.datetime.plus

/** Why the mark-done sheet can't be saved (prototype.js `saveMark`). */
sealed interface MarkDoneError : Error {
    data object DateInFuture : MarkDoneError
    data object OilKmMissing : MarkDoneError
    data class KmBelowLastOilChange(val lastOilChangeKm: Int) : MarkDoneError
}

data class MarkDoneErrors(
    val date: MarkDoneError? = null,
    val km: MarkDoneError? = null,
) {
    val isEmpty: Boolean get() = date == null && km == null
}

/** The done date can't be in the future; oil needs a km that is not below the last oil change. */
fun validateMarkDone(
    car: Car,
    type: TrackedItemType,
    doneDate: LocalDate,
    km: Int?,
    today: LocalDate,
): MarkDoneErrors = MarkDoneErrors(
    date = if (doneDate > today) MarkDoneError.DateInFuture else null,
    km = when {
        type != TrackedItemType.OIL_CHANGE -> null
        km == null -> MarkDoneError.OilKmMissing
        km < car.lastOilChangeKm -> MarkDoneError.KmBelowLastOilChange(car.lastOilChangeKm)
        else -> null
    },
)

/** What the sheet shows as "Next due" before saving. */
sealed interface NextDue {
    /** Insurance, kasko: "Next due: <date>". MTV: "Next payment: <date>". */
    data class OnDate(val date: LocalDate) : NextDue

    /** "Next inspection: <date> (every <years> years)". */
    data class Inspection(val date: LocalDate, val years: Int) : NextDue

    /** "Next oil change at <km> km", plus "or by <date>, whichever comes first" with a time limit. */
    data class Oil(val km: Long, val byDate: LocalDate?) : NextDue
}

/** The due date after marking [type] done, as the sheet previews it. */
fun nextDuePreview(car: Car, currentKm: Int, type: TrackedItemType, doneDate: LocalDate, km: Int?): NextDue {
    val after = car.markedDone(type, doneDate, km ?: currentKm)
    return when (type) {
        TrackedItemType.INSURANCE -> NextDue.OnDate(after.insuranceEndDate)
        TrackedItemType.KASKO -> NextDue.OnDate(after.kaskoEndDate ?: car.insuranceEndDate)
        TrackedItemType.VEHICLE_INSPECTION -> NextDue.Inspection(after.nextInspectionDate, car.inspectionInterval.years)
        TrackedItemType.MTV -> NextDue.OnDate(after.mtvNextDueDate ?: doneDate)
        TrackedItemType.OIL_CHANGE -> NextDue.Oil(
            km = (km ?: currentKm).toLong() + car.oilChangeIntervalKm,
            byDate = car.oilChangeTimeLimitMonths?.let { doneDate.plus(DatePeriod(months = it)) },
        )
    }
}

/**
 * The car with [type] rolled forward and the history record to save with it. Oil change uses
 * [km], or the current km when empty. The note is trimmed; a blank note is not saved.
 */
fun markDone(
    car: Car,
    currentKm: Int,
    type: TrackedItemType,
    doneDate: LocalDate,
    km: Int?,
    note: String,
): Pair<Car, HistoryRecord> {
    val recordKm = if (type == TrackedItemType.OIL_CHANGE) km ?: currentKm else km
    val record = HistoryRecord(
        carId = car.id,
        type = historyTypeFor(type, car),
        date = doneDate,
        km = recordKm,
        note = note.trim().ifEmpty { null },
    )
    return car.markedDone(type, doneDate, recordKm) to record
}
