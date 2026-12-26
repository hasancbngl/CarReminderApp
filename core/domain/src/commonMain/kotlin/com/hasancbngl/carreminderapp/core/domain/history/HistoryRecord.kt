package com.hasancbngl.carreminderapp.core.domain.history

import kotlinx.datetime.LocalDate

/**
 * A "Mark done" saved to a car's history.
 *
 * @property id `0` for a record that has not been saved yet.
 * @property km required for [HistoryType.OIL_CHANGE], optional for the others.
 */
data class HistoryRecord(
    val id: Long = 0,
    val carId: Long,
    val type: HistoryType,
    val date: LocalDate,
    val km: Int?,
    val note: String?,
)
