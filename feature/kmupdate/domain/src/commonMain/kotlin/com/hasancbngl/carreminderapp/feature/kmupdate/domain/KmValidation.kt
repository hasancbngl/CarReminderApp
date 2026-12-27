package com.hasancbngl.carreminderapp.feature.kmupdate.domain

import com.hasancbngl.carreminderapp.core.domain.util.Error

sealed interface KmUpdateError : Error {
    data object Missing : KmUpdateError
    data class BelowLastEntry(val lastKm: Int) : KmUpdateError
}

/** A new km reading must be entered and can't be lower than the last entry (equal is fine). */
fun validateKmUpdate(km: Int?, lastKm: Int?): KmUpdateError? = when {
    km == null -> KmUpdateError.Missing
    lastKm != null && km < lastKm -> KmUpdateError.BelowLastEntry(lastKm)
    else -> null
}
