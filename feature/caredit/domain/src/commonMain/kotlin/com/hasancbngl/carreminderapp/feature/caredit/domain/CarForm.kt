package com.hasancbngl.carreminderapp.feature.caredit.domain

import com.hasancbngl.carreminderapp.core.domain.car.Car
import com.hasancbngl.carreminderapp.core.domain.car.InspectionInterval
import com.hasancbngl.carreminderapp.core.domain.car.normalizePlate
import com.hasancbngl.carreminderapp.core.domain.util.Error
import kotlinx.datetime.LocalDate

/** The Add / Edit car form fields, in the order they appear. */
enum class CarFormField {
    PLATE,
    NAME,
    INSURANCE_END,
    KASKO_END,
    INSPECTION_NEXT,
    OIL_INTERVAL,
    OIL_MONTHS,
    OIL_LAST_KM,
    OIL_LAST_DATE,
    CURRENT_KM,
}

/** Why a form field is invalid (prototype.js `validate`). */
sealed interface CarFormError : Error {
    data object PlateEmpty : CarFormError
    data object PlateFormat : CarFormError
    data object PlateTaken : CarFormError
    data object NameEmpty : CarFormError
    data object InsuranceMissing : CarFormError
    data object KaskoMissing : CarFormError
    data object InspectionMissing : CarFormError
    data object IntervalMissing : CarFormError
    data object IntervalOutOfRange : CarFormError
    data object MonthsOutOfRange : CarFormError
    data object OilKmMissing : CarFormError
    data object OilDateMissing : CarFormError
    data object OilDateInFuture : CarFormError
    data object CurrentKmMissing : CarFormError
    data object CurrentKmBelowOilChange : CarFormError
    data class CurrentKmBelowLastEntry(val lastKm: Int) : CarFormError
}

const val MIN_OIL_INTERVAL_KM = 1_000
const val MAX_OIL_INTERVAL_KM = 50_000
val OIL_MONTHS_RANGE = 1..36

/**
 * What the user entered. Number fields are `null` when empty.
 *
 * @property oilMonths the optional time limit; `null` when left empty.
 */
data class CarFormInput(
    val plate: String,
    val name: String,
    val insuranceEndDate: LocalDate?,
    val hasKasko: Boolean,
    val kaskoEndDate: LocalDate?,
    val nextInspectionDate: LocalDate?,
    val inspectionInterval: InspectionInterval,
    val oilIntervalKm: Int?,
    val oilMonths: Int?,
    val lastOilChangeKm: Int?,
    val lastOilChangeDate: LocalDate?,
    val currentKm: Int?,
    val isMtvEnabled: Boolean,
)

/**
 * Every invalid field with its error; empty when the form can be saved.
 *
 * @param takenPlates normalized plates of the other cars.
 * @param latestKm the editing car's newest km entry; the current km can't go below it.
 */
fun validateCarForm(
    input: CarFormInput,
    today: LocalDate,
    takenPlates: Set<String>,
    latestKm: Int? = null,
): Map<CarFormField, CarFormError> = buildMap {
    val plate = normalizePlate(input.plate)
    when {
        input.plate.isBlank() -> put(CarFormField.PLATE, CarFormError.PlateEmpty)
        !TURKISH_PLATE.matches(plate) -> put(CarFormField.PLATE, CarFormError.PlateFormat)
        plate in takenPlates -> put(CarFormField.PLATE, CarFormError.PlateTaken)
    }
    if (input.name.isBlank()) put(CarFormField.NAME, CarFormError.NameEmpty)
    if (input.insuranceEndDate == null) put(CarFormField.INSURANCE_END, CarFormError.InsuranceMissing)
    if (input.hasKasko && input.kaskoEndDate == null) put(CarFormField.KASKO_END, CarFormError.KaskoMissing)
    if (input.nextInspectionDate == null) put(CarFormField.INSPECTION_NEXT, CarFormError.InspectionMissing)
    when (val interval = input.oilIntervalKm) {
        null -> put(CarFormField.OIL_INTERVAL, CarFormError.IntervalMissing)
        !in MIN_OIL_INTERVAL_KM..MAX_OIL_INTERVAL_KM -> put(CarFormField.OIL_INTERVAL, CarFormError.IntervalOutOfRange)
    }
    input.oilMonths?.let { if (it !in OIL_MONTHS_RANGE) put(CarFormField.OIL_MONTHS, CarFormError.MonthsOutOfRange) }
    if (input.lastOilChangeKm == null) put(CarFormField.OIL_LAST_KM, CarFormError.OilKmMissing)
    when {
        input.lastOilChangeDate == null -> put(CarFormField.OIL_LAST_DATE, CarFormError.OilDateMissing)
        input.lastOilChangeDate > today -> put(CarFormField.OIL_LAST_DATE, CarFormError.OilDateInFuture)
    }
    val current = input.currentKm
    val lastOil = input.lastOilChangeKm
    when {
        current == null -> put(CarFormField.CURRENT_KM, CarFormError.CurrentKmMissing)
        lastOil != null && current < lastOil -> put(CarFormField.CURRENT_KM, CarFormError.CurrentKmBelowOilChange)
        latestKm != null && current < latestKm -> put(CarFormField.CURRENT_KM, CarFormError.CurrentKmBelowLastEntry(latestKm))
    }
}

/**
 * The car to save from a valid [CarFormInput]. [existing] keeps the id and the MTV state of the
 * car being edited. Call only when [validateCarForm] returned no errors.
 */
fun CarFormInput.toCar(existing: Car?): Car = Car(
    id = existing?.id ?: 0,
    plate = normalizePlate(plate),
    name = name.trim(),
    insuranceEndDate = requireNotNull(insuranceEndDate),
    kaskoEndDate = if (hasKasko) requireNotNull(kaskoEndDate) else null,
    nextInspectionDate = requireNotNull(nextInspectionDate),
    inspectionInterval = inspectionInterval,
    oilChangeIntervalKm = requireNotNull(oilIntervalKm),
    oilChangeTimeLimitMonths = oilMonths,
    lastOilChangeKm = requireNotNull(lastOilChangeKm),
    lastOilChangeDate = requireNotNull(lastOilChangeDate),
    isMtvEnabled = isMtvEnabled,
    mtvNextDueDate = existing?.mtvNextDueDate,
)

/** Province code 01–81, 1–3 letters (Turkish alphabet), 2–5 digits: "34 ABC 123". */
private val TURKISH_PLATE = Regex("^(0[1-9]|[1-7][0-9]|8[01]) [A-ZÇĞİÖŞÜ]{1,3} [0-9]{2,5}$")
