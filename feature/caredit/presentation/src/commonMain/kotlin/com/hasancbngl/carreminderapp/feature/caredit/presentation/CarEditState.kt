package com.hasancbngl.carreminderapp.feature.caredit.presentation

import androidx.compose.runtime.Immutable
import com.hasancbngl.carreminderapp.core.domain.car.InspectionInterval
import com.hasancbngl.carreminderapp.feature.caredit.domain.CarFormError
import com.hasancbngl.carreminderapp.feature.caredit.domain.CarFormField
import kotlinx.datetime.LocalDate

/**
 * The Add / Edit car form. Text fields live in [CarEditViewModel] as `TextFieldState`s; this
 * holds everything else.
 *
 * @property errors shown only after Save was tapped once, then kept up to date while typing.
 * @property nextMtvDate the date shown in the MTV switch subtitle.
 * @property deleteDialog non-null while the delete confirmation is open.
 */
@Immutable
data class CarEditState(
    val isEditing: Boolean = false,
    val isLoading: Boolean = false,
    val today: LocalDate = LocalDate(1970, 1, 1),
    val insuranceEndDate: LocalDate? = null,
    val hasKasko: Boolean = false,
    val kaskoEndDate: LocalDate? = null,
    val nextInspectionDate: LocalDate? = null,
    val inspectionInterval: InspectionInterval = InspectionInterval.TWO_YEARS,
    val lastOilChangeDate: LocalDate? = null,
    val isMtvEnabled: Boolean = true,
    val nextMtvDate: LocalDate = LocalDate(1970, 1, 31),
    val errors: Map<CarFormField, CarFormError> = emptyMap(),
    val isSaving: Boolean = false,
    val deleteDialog: DeleteDialogUi? = null,
)

@Immutable
data class DeleteDialogUi(
    val plate: String,
    val name: String,
    val historyCount: Int,
)

sealed interface CarEditAction {
    data class OnInsuranceEndChange(val date: LocalDate) : CarEditAction
    data class OnKaskoToggle(val enabled: Boolean) : CarEditAction
    data class OnKaskoEndChange(val date: LocalDate) : CarEditAction
    data class OnInspectionNextChange(val date: LocalDate) : CarEditAction
    data class OnInspectionIntervalChange(val interval: InspectionInterval) : CarEditAction
    data class OnLastOilChangeDateChange(val date: LocalDate) : CarEditAction
    data class OnMtvToggle(val enabled: Boolean) : CarEditAction
    data object OnPlateFocusLost : CarEditAction
    data object OnSaveClick : CarEditAction
    data object OnDeleteClick : CarEditAction
    data object OnDeleteConfirm : CarEditAction
    data object OnDeleteDismiss : CarEditAction
}

sealed interface CarEditEvent {
    /** Saved: close the form. */
    data object Saved : CarEditEvent

    /** The car is gone: go back to the car list. */
    data object Deleted : CarEditEvent

    /** Save found invalid fields: scroll up to the banner. */
    data object ShowErrors : CarEditEvent

    /** The car to edit no longer exists. */
    data object NotFound : CarEditEvent
}
