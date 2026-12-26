package com.hasancbngl.carreminderapp.core.domain.km

import kotlinx.datetime.LocalDate

/** One odometer reading of a car. [id] is `0` for an entry that has not been saved yet. */
data class KmEntry(
    val id: Long = 0,
    val carId: Long,
    val km: Int,
    val date: LocalDate,
)
