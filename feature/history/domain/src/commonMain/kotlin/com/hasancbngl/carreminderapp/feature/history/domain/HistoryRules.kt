package com.hasancbngl.carreminderapp.feature.history.domain

import com.hasancbngl.carreminderapp.core.domain.history.HistoryRecord
import com.hasancbngl.carreminderapp.core.domain.history.HistoryType
import com.hasancbngl.carreminderapp.core.domain.util.Error
import kotlinx.datetime.LocalDate
import kotlinx.datetime.Month

/** The type filter chips. MTV covers both halves. */
enum class HistoryFilter {
    ALL,
    INSURANCE,
    KASKO,
    VEHICLE_INSPECTION,
    OIL_CHANGE,
    MTV,
    ;

    fun matches(type: HistoryType): Boolean = when (this) {
        ALL -> true
        INSURANCE -> type == HistoryType.INSURANCE
        KASKO -> type == HistoryType.KASKO
        VEHICLE_INSPECTION -> type == HistoryType.VEHICLE_INSPECTION
        OIL_CHANGE -> type == HistoryType.OIL_CHANGE
        MTV -> type == HistoryType.MTV_JANUARY || type == HistoryType.MTV_JULY
    }
}

/** Records of one month, newest first. */
data class HistoryMonth(
    val year: Int,
    val month: Month,
    val records: List<HistoryRecord>,
)

/** Newest first (date, then the one saved last), filtered, grouped by month. */
fun groupHistory(records: List<HistoryRecord>, filter: HistoryFilter): List<HistoryMonth> = records
    .filter { filter.matches(it.type) }
    .sortedWith(compareByDescending<HistoryRecord> { it.date }.thenByDescending { it.id })
    .groupBy { it.date.year to it.date.month }
    .map { (key, list) -> HistoryMonth(key.first, key.second, list) }

/** Why an edited record can't be saved. */
sealed interface RecordEditError : Error {
    data object DateInFuture : RecordEditError
    data object OilKmMissing : RecordEditError
}

data class RecordEditErrors(
    val date: RecordEditError? = null,
    val km: RecordEditError? = null,
) {
    val isEmpty: Boolean get() = date == null && km == null
}

/** The date can't be in the future; oil change records need a km. */
fun validateRecordEdit(type: HistoryType, date: LocalDate, km: Int?, today: LocalDate) = RecordEditErrors(
    date = if (date > today) RecordEditError.DateInFuture else null,
    km = if (type == HistoryType.OIL_CHANGE && km == null) RecordEditError.OilKmMissing else null,
)
