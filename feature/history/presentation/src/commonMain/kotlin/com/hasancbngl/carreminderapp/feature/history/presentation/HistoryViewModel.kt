package com.hasancbngl.carreminderapp.feature.history.presentation

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hasancbngl.carreminderapp.core.domain.car.CarRepository
import com.hasancbngl.carreminderapp.core.domain.history.HistoryType
import com.hasancbngl.carreminderapp.core.domain.util.DataError
import com.hasancbngl.carreminderapp.core.domain.util.EmptyResult
import com.hasancbngl.carreminderapp.core.domain.util.Result
import com.hasancbngl.carreminderapp.core.presentation.snackbar.SnackbarController
import com.hasancbngl.carreminderapp.core.presentation.snackbar.SnackbarMessage
import com.hasancbngl.carreminderapp.core.presentation.util.UiText
import com.hasancbngl.carreminderapp.core.presentation.util.toKmOrNull
import com.hasancbngl.carreminderapp.core.presentation.util.toUiText
import com.hasancbngl.carreminderapp.feature.history.domain.HistoryFilter
import com.hasancbngl.carreminderapp.feature.history.domain.groupHistory
import com.hasancbngl.carreminderapp.feature.history.domain.validateRecordEdit
import com.hasancbngl.carreminderapp.feature.history.presentation.generated.resources.Res
import com.hasancbngl.carreminderapp.feature.history.presentation.generated.resources.record_deleted
import com.hasancbngl.carreminderapp.feature.history.presentation.generated.resources.record_updated
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.datetime.TimeZone
import kotlinx.datetime.todayIn
import kotlin.time.Clock
import com.hasancbngl.carreminderapp.core.presentation.snackbar.SnackbarMessage as Message

/** A car's history, newest first and grouped by month, with a type filter and record editing. */
class HistoryViewModel(
    savedStateHandle: SavedStateHandle,
    private val carRepository: CarRepository,
    private val snackbarController: SnackbarController,
    private val clock: Clock,
    private val timeZone: TimeZone,
) : ViewModel() {

    private val carId: Long = requireNotNull(savedStateHandle.get<Long>(CAR_ID_KEY))

    val editKm = TextFieldState()
    val editNote = TextFieldState()

    private val filter = MutableStateFlow(HistoryFilter.ALL)
    private val _state = MutableStateFlow(HistoryState())
    val state = _state.asStateFlow()

    private val _events = Channel<HistoryEvent>()
    val events = _events.receiveAsFlow()

    init {
        viewModelScope.launch {
            combine(carRepository.observeCar(carId), carRepository.observeHistory(carId), filter) { car, records, f ->
                Triple(car, records, f)
            }.collect { (car, records, f) ->
                if (car == null) {
                    _events.send(HistoryEvent.NotFound)
                    return@collect
                }
                _state.update {
                    it.copy(
                        isLoading = false,
                        plate = car.car.plate,
                        name = car.car.name,
                        today = clock.todayIn(timeZone),
                        filter = f,
                        hasRecords = records.isNotEmpty(),
                        isKaskoFilterEnabled = car.car.kaskoEndDate != null || records.any { r -> r.type == HistoryType.KASKO },
                        months = groupHistory(records, f),
                    )
                }
            }
        }
    }

    fun onAction(action: HistoryAction) {
        when (action) {
            is HistoryAction.OnFilterClick -> filter.value = action.filter
            is HistoryAction.OnRecordClick -> {
                editKm.setTextAndPlaceCursorAtEnd(action.record.km?.toString().orEmpty())
                editNote.setTextAndPlaceCursorAtEnd(action.record.note.orEmpty())
                _state.update { it.copy(editSheet = EditRecordUi(action.record, action.record.date)) }
            }
            is HistoryAction.OnEditDateChange ->
                _state.update { s -> s.copy(editSheet = s.editSheet?.copy(date = action.date)) }
            HistoryAction.OnEditSave -> save()
            HistoryAction.OnEditDelete -> delete()
            HistoryAction.OnEditDismiss -> _state.update { it.copy(editSheet = null) }
        }
    }

    private fun save() {
        val sheet = _state.value.editSheet ?: return
        val km = editKm.text.toKmOrNull()
        val errors = validateRecordEdit(sheet.record.type, sheet.date, km, clock.todayIn(timeZone))
        if (!errors.isEmpty) {
            _state.update { it.copy(editSheet = sheet.copy(errors = errors)) }
            return
        }
        val edited = sheet.record.copy(date = sheet.date, km = km, note = editNote.text.toString().trim().ifEmpty { null })
        changeWithUndo(Res.string.record_updated) { carRepository.updateHistoryRecord(edited) }
    }

    private fun delete() {
        val sheet = _state.value.editSheet ?: return
        changeWithUndo(Res.string.record_deleted) { carRepository.deleteHistoryRecord(sheet.record.id) }
    }

    /** Runs [change], closes the sheet and shows [message] with an Undo that restores the car. */
    private fun changeWithUndo(
        message: org.jetbrains.compose.resources.StringResource,
        change: suspend () -> EmptyResult<DataError.Local>,
    ) {
        _state.update { it.copy(editSheet = null) }
        viewModelScope.launch {
            val snapshot = (carRepository.snapshot(carId) as? Result.Success)?.data
            when (val result = change()) {
                is Result.Success -> snackbarController.show(
                    Message(UiText.Resource(message), undo = snapshot?.let { { carRepository.restore(it) } }),
                )
                is Result.Error -> snackbarController.show(SnackbarMessage(result.error.toUiText()))
            }
        }
    }

    companion object {
        const val CAR_ID_KEY = "carId"
    }
}
