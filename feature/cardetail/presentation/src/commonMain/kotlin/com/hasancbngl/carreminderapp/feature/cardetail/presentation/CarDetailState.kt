package com.hasancbngl.carreminderapp.feature.cardetail.presentation

import androidx.compose.runtime.Immutable
import com.hasancbngl.carreminderapp.core.domain.tracking.OilChangeItem
import com.hasancbngl.carreminderapp.core.domain.tracking.TrackedItem
import com.hasancbngl.carreminderapp.core.domain.tracking.TrackedItemType
import com.hasancbngl.carreminderapp.feature.cardetail.domain.MarkDoneErrors
import com.hasancbngl.carreminderapp.feature.cardetail.domain.NextDue
import kotlinx.datetime.LocalDate

/**
 * @property items every item except oil, most urgent first; oil has its own card.
 * @property lastKmDate date of the newest km entry, `null` if the car has none.
 * @property sheet the open mark-done sheet, if any.
 */
@Immutable
data class CarDetailState(
    val isLoading: Boolean = true,
    val carId: Long = 0,
    val plate: String = "",
    val name: String = "",
    val today: LocalDate = LocalDate(1970, 1, 1),
    val currentKm: Int = 0,
    val lastKmDate: LocalDate? = null,
    val isKmStale: Boolean = false,
    val oil: OilChangeItem? = null,
    val items: List<TrackedItem> = emptyList(),
    val hasKasko: Boolean = true,
    val isMtvEnabled: Boolean = true,
    val sheet: MarkDoneSheetUi? = null,
    /** Non-null while the km update sheet is open; changes on every opening. */
    val kmSheetSession: Int? = null,
)

/** The mark-done sheet for [item]. Km and note fields live in the ViewModel. */
@Immutable
data class MarkDoneSheetUi(
    val item: TrackedItem,
    val doneDate: LocalDate,
    val nextDue: NextDue,
    val errors: MarkDoneErrors = MarkDoneErrors(),
    val isSaving: Boolean = false,
)

sealed interface CarDetailAction {
    data class OnMarkDoneClick(val type: TrackedItemType) : CarDetailAction
    data class OnDoneDateChange(val date: LocalDate) : CarDetailAction
    data object OnSheetSave : CarDetailAction
    data object OnSheetDismiss : CarDetailAction
    data object OnUpdateKmClick : CarDetailAction
    data object OnKmSheetDismiss : CarDetailAction
}

sealed interface CarDetailEvent {
    /** The car was deleted or never existed. */
    data object NotFound : CarDetailEvent
}
