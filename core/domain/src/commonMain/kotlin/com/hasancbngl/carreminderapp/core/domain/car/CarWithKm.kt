package com.hasancbngl.carreminderapp.core.domain.car

import com.hasancbngl.carreminderapp.core.domain.km.KmEntry

/**
 * A car together with all its km entries, newest first (latest date; on the same date the one
 * saved last). The newest entry is the car's current km.
 */
data class CarWithKm(
    val car: Car,
    val kmEntries: List<KmEntry>,
) {
    /** `null` only if the car has no km entry at all. */
    val latestKmEntry: KmEntry? get() = kmEntries.firstOrNull()
}
