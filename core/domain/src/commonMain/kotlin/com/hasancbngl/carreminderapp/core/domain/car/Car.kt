package com.hasancbngl.carreminderapp.core.domain.car

import kotlinx.datetime.LocalDate

/**
 * A car and the data the user enters for its tracked items.
 *
 * Current km is not stored here: it is the newest [com.hasancbngl.carreminderapp.core.domain.km.KmEntry]
 * of the car (see [CarWithKm]).
 *
 * @property id `0` for a car that has not been saved yet.
 * @property kaskoEndDate `null` when the car has no kasko; the kasko item is hidden then.
 * @property oilChangeTimeLimitMonths optional time limit; `null` means only the km limit applies.
 * @property mtvJanuaryPaidYear year whose January MTV half was marked paid, `null` if never.
 * @property mtvJulyPaidYear year whose July MTV half was marked paid, `null` if never.
 */
data class Car(
    val id: Long = 0,
    val plate: String,
    val name: String,
    val insuranceEndDate: LocalDate,
    val kaskoEndDate: LocalDate?,
    val nextInspectionDate: LocalDate,
    val inspectionInterval: InspectionInterval,
    val oilChangeIntervalKm: Int,
    val oilChangeTimeLimitMonths: Int?,
    val lastOilChangeKm: Int,
    val lastOilChangeDate: LocalDate,
    val isMtvEnabled: Boolean,
    val mtvJanuaryPaidYear: Int? = null,
    val mtvJulyPaidYear: Int? = null,
)
