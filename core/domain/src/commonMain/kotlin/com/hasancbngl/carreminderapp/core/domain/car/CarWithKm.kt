package com.hasancbngl.carreminderapp.core.domain.car

import com.hasancbngl.carreminderapp.core.domain.km.KmEntry

/**
 * A car together with its newest km entry, which is the car's current km.
 * [latestKmEntry] is `null` only if the car has no km entry at all.
 */
data class CarWithKm(
    val car: Car,
    val latestKmEntry: KmEntry?,
)
