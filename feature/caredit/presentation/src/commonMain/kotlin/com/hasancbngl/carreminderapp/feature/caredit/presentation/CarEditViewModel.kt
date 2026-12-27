package com.hasancbngl.carreminderapp.feature.caredit.presentation

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hasancbngl.carreminderapp.core.domain.car.Car
import com.hasancbngl.carreminderapp.core.domain.car.CarRepository
import com.hasancbngl.carreminderapp.core.domain.car.normalizePlate
import com.hasancbngl.carreminderapp.core.domain.tracking.currentKm
import com.hasancbngl.carreminderapp.core.domain.tracking.nextMtvDate
import com.hasancbngl.carreminderapp.core.domain.util.DataError
import com.hasancbngl.carreminderapp.core.domain.util.Result
import com.hasancbngl.carreminderapp.core.presentation.snackbar.SnackbarController
import com.hasancbngl.carreminderapp.core.presentation.snackbar.SnackbarMessage
import com.hasancbngl.carreminderapp.core.presentation.util.UiText
import com.hasancbngl.carreminderapp.core.presentation.util.toKmOrNull
import com.hasancbngl.carreminderapp.core.presentation.util.toUiText
import com.hasancbngl.carreminderapp.feature.caredit.domain.CarFormError
import com.hasancbngl.carreminderapp.feature.caredit.domain.CarFormField
import com.hasancbngl.carreminderapp.feature.caredit.domain.CarFormInput
import com.hasancbngl.carreminderapp.feature.caredit.domain.toCar
import com.hasancbngl.carreminderapp.feature.caredit.domain.validateCarForm
import com.hasancbngl.carreminderapp.feature.caredit.presentation.generated.resources.Res
import com.hasancbngl.carreminderapp.feature.caredit.presentation.generated.resources.car_added
import com.hasancbngl.carreminderapp.feature.caredit.presentation.generated.resources.car_deleted
import com.hasancbngl.carreminderapp.feature.caredit.presentation.generated.resources.changes_saved
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.todayIn
import kotlin.time.Clock

/** Add car (route `carId` 0) or Edit car. Behaviour follows prototype.js `screenForm` / `saveCar`. */
class CarEditViewModel(
    savedStateHandle: SavedStateHandle,
    private val carRepository: CarRepository,
    private val snackbarController: SnackbarController,
    clock: Clock,
    timeZone: TimeZone,
) : ViewModel() {

    private val carId: Long = savedStateHandle.get<Long>(CAR_ID_KEY) ?: NEW_CAR_ID
    private val isEditing = carId != NEW_CAR_ID
    private val today: LocalDate = clock.todayIn(timeZone)

    val plate = TextFieldState()
    val name = TextFieldState()
    val oilIntervalKm = TextFieldState(DEFAULT_OIL_INTERVAL_KM.toString())
    val oilMonths = TextFieldState(DEFAULT_OIL_MONTHS.toString())
    val lastOilChangeKm = TextFieldState()
    val currentKm = TextFieldState()

    private val _state = MutableStateFlow(
        CarEditState(
            isEditing = isEditing,
            isLoading = isEditing,
            today = today,
            lastOilChangeDate = today,
            nextMtvDate = nextMtvDate(today),
        ),
    )
    val state = _state.asStateFlow()

    private val _events = Channel<CarEditEvent>()
    val events = _events.receiveAsFlow()

    private var editedCar: Car? = null
    private var latestKm: Int? = null
    private var submitted = false

    init {
        if (isEditing) viewModelScope.launch { loadCar() }
        viewModelScope.launch {
            snapshotFlow { textFields.map { it.text.toString() } }.drop(1).collect { revalidate() }
        }
    }

    private val textFields get() = listOf(plate, name, oilIntervalKm, oilMonths, lastOilChangeKm, currentKm)

    fun onAction(action: CarEditAction) {
        when (action) {
            is CarEditAction.OnInsuranceEndChange -> updateForm { it.copy(insuranceEndDate = action.date) }
            is CarEditAction.OnKaskoToggle -> updateForm { it.copy(hasKasko = action.enabled) }
            is CarEditAction.OnKaskoEndChange -> updateForm { it.copy(kaskoEndDate = action.date) }
            is CarEditAction.OnInspectionNextChange -> updateForm { it.copy(nextInspectionDate = action.date) }
            is CarEditAction.OnInspectionIntervalChange -> updateForm { it.copy(inspectionInterval = action.interval) }
            is CarEditAction.OnLastOilChangeDateChange -> updateForm { it.copy(lastOilChangeDate = action.date) }
            is CarEditAction.OnMtvToggle -> updateForm { it.copy(isMtvEnabled = action.enabled) }
            CarEditAction.OnPlateFocusLost -> normalizePlateField()
            CarEditAction.OnSaveClick -> save()
            CarEditAction.OnDeleteClick -> openDeleteDialog()
            CarEditAction.OnDeleteConfirm -> delete()
            CarEditAction.OnDeleteDismiss -> _state.update { it.copy(deleteDialog = null) }
        }
    }

    private suspend fun loadCar() {
        val stored = carRepository.observeCar(carId).first()
        if (stored == null) {
            _events.send(CarEditEvent.NotFound)
            return
        }
        val car = stored.car
        editedCar = car
        latestKm = stored.latestKmEntry?.km
        plate.setTextAndPlaceCursorAtEnd(car.plate)
        name.setTextAndPlaceCursorAtEnd(car.name)
        oilIntervalKm.setTextAndPlaceCursorAtEnd(car.oilChangeIntervalKm.toString())
        oilMonths.setTextAndPlaceCursorAtEnd(car.oilChangeTimeLimitMonths?.toString().orEmpty())
        lastOilChangeKm.setTextAndPlaceCursorAtEnd(car.lastOilChangeKm.toString())
        currentKm.setTextAndPlaceCursorAtEnd(currentKm(car, stored.kmEntries).toString())
        _state.update {
            it.copy(
                isLoading = false,
                insuranceEndDate = car.insuranceEndDate,
                hasKasko = car.kaskoEndDate != null,
                kaskoEndDate = car.kaskoEndDate,
                nextInspectionDate = car.nextInspectionDate,
                inspectionInterval = car.inspectionInterval,
                lastOilChangeDate = car.lastOilChangeDate,
                isMtvEnabled = car.isMtvEnabled,
                nextMtvDate = car.mtvNextDueDate ?: nextMtvDate(today),
            )
        }
    }

    private fun updateForm(transform: (CarEditState) -> CarEditState) {
        _state.update(transform)
        viewModelScope.launch { revalidate() }
    }

    private fun normalizePlateField() {
        val typed = plate.text.toString()
        if (typed.isBlank()) return
        val normalized = normalizePlate(typed)
        if (normalized != typed) plate.setTextAndPlaceCursorAtEnd(normalized)
    }

    private fun input(state: CarEditState) = CarFormInput(
        plate = plate.text.toString(),
        name = name.text.toString(),
        insuranceEndDate = state.insuranceEndDate,
        hasKasko = state.hasKasko,
        kaskoEndDate = state.kaskoEndDate,
        nextInspectionDate = state.nextInspectionDate,
        inspectionInterval = state.inspectionInterval,
        oilIntervalKm = oilIntervalKm.text.toKmOrNull(),
        oilMonths = oilMonths.text.toKmOrNull(),
        lastOilChangeKm = lastOilChangeKm.text.toKmOrNull(),
        lastOilChangeDate = state.lastOilChangeDate,
        currentKm = currentKm.text.toKmOrNull(),
        isMtvEnabled = state.isMtvEnabled,
    )

    private suspend fun validate(): Map<CarFormField, CarFormError> {
        val taken = carRepository.observeCars().first()
            .filter { it.car.id != carId }
            .map { it.car.plate }
            .toSet()
        return validateCarForm(input(_state.value), today, taken, latestKm)
    }

    private suspend fun revalidate() {
        if (!submitted) return
        val errors = validate()
        _state.update { it.copy(errors = errors) }
    }

    private fun save() {
        if (_state.value.isSaving || _state.value.isLoading) return
        viewModelScope.launch {
            submitted = true
            normalizePlateField()
            val errors = validate()
            _state.update { it.copy(errors = errors) }
            if (errors.isNotEmpty()) {
                _events.send(CarEditEvent.ShowErrors)
                return@launch
            }
            _state.update { it.copy(isSaving = true) }
            val formInput = input(_state.value)
            val car = formInput.toCar(editedCar)
            val km = requireNotNull(formInput.currentKm)
            if (isEditing) saveChanges(car, km) else addCar(car, km)
        }
    }

    private suspend fun addCar(car: Car, km: Int) {
        when (val result = carRepository.addCar(car, km, today)) {
            is Result.Success -> {
                snackbarController.show(SnackbarMessage(UiText.Resource(Res.string.car_added, arrayOf(car.plate))))
                _events.send(CarEditEvent.Saved)
            }
            is Result.Error -> onSaveFailed(result.error)
        }
    }

    private suspend fun saveChanges(car: Car, km: Int) {
        val snapshot = (carRepository.snapshot(carId) as? Result.Success)?.data
        when (val result = carRepository.updateCar(car, km, today)) {
            is Result.Success -> {
                snackbarController.show(
                    SnackbarMessage(
                        text = UiText.Resource(Res.string.changes_saved),
                        undo = snapshot?.let { { carRepository.restore(it) } },
                    ),
                )
                _events.send(CarEditEvent.Saved)
            }
            is Result.Error -> onSaveFailed(result.error)
        }
    }

    private suspend fun onSaveFailed(error: DataError.Local) {
        _state.update { it.copy(isSaving = false) }
        if (error == DataError.Local.ALREADY_EXISTS) {
            _state.update { it.copy(errors = it.errors + (CarFormField.PLATE to CarFormError.PlateTaken)) }
            _events.send(CarEditEvent.ShowErrors)
        } else {
            snackbarController.show(SnackbarMessage(error.toUiText()))
        }
    }

    private fun openDeleteDialog() {
        val car = editedCar ?: return
        viewModelScope.launch {
            val count = carRepository.observeHistory(carId).first().size
            _state.update { it.copy(deleteDialog = DeleteDialogUi(car.plate, car.name, count)) }
        }
    }

    private fun delete() {
        val car = editedCar ?: return
        _state.update { it.copy(deleteDialog = null) }
        viewModelScope.launch {
            when (val result = carRepository.deleteCar(carId)) {
                is Result.Success -> {
                    snackbarController.show(SnackbarMessage(UiText.Resource(Res.string.car_deleted, arrayOf(car.plate))))
                    _events.send(CarEditEvent.Deleted)
                }
                is Result.Error -> snackbarController.show(SnackbarMessage(result.error.toUiText()))
            }
        }
    }

    companion object {
        const val CAR_ID_KEY = "carId"
        const val NEW_CAR_ID = 0L
        const val DEFAULT_OIL_INTERVAL_KM = 10_000
        const val DEFAULT_OIL_MONTHS = 12
    }
}
