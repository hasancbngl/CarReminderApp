package com.hasancbngl.carreminderapp.feature.history.presentation

import androidx.compose.runtime.Immutable
import com.hasancbngl.carreminderapp.core.domain.history.HistoryRecord
import com.hasancbngl.carreminderapp.feature.history.domain.HistoryFilter
import com.hasancbngl.carreminderapp.feature.history.domain.HistoryMonth
import com.hasancbngl.carreminderapp.feature.history.domain.RecordEditErrors
import kotlinx.datetime.LocalDate

/**
 * @property hasRecords the car has at least one record (before filtering).
 * @property isKaskoFilterEnabled the car has kasko or kasko records.
 */
@Immutable
data class HistoryState(
    val isLoading: Boolean = true,
    val plate: String = "",
    val name: String = "",
    val today: LocalDate = LocalDate(1970, 1, 1),
    val filter: HistoryFilter = HistoryFilter.ALL,
    val hasRecords: Boolean = false,
    val isKaskoFilterEnabled: Boolean = false,
    val months: List<HistoryMonth> = emptyList(),
    val editSheet: EditRecordUi? = null,
)

/** The edit-record sheet. Km and note fields live in the ViewModel. */
@Immutable
data class EditRecordUi(
    val record: HistoryRecord,
    val date: LocalDate,
    val errors: RecordEditErrors = RecordEditErrors(),
)

sealed interface HistoryAction {
    data class OnFilterClick(val filter: HistoryFilter) : HistoryAction
    data class OnRecordClick(val record: HistoryRecord) : HistoryAction
    data class OnEditDateChange(val date: LocalDate) : HistoryAction
    data object OnEditSave : HistoryAction
    data object OnEditDelete : HistoryAction
    data object OnEditDismiss : HistoryAction
}

sealed interface HistoryEvent {
    data object NotFound : HistoryEvent
}
