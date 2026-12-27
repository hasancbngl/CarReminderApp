package com.hasancbngl.carreminderapp.feature.cardetail.presentation

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hasancbngl.carreminderapp.core.domain.car.CarRepository
import com.hasancbngl.carreminderapp.core.domain.car.CarWithKm
import com.hasancbngl.carreminderapp.core.domain.tracking.OilChangeItem
import com.hasancbngl.carreminderapp.core.domain.tracking.TrackedItemType
import com.hasancbngl.carreminderapp.core.domain.tracking.currentKm
import com.hasancbngl.carreminderapp.core.domain.tracking.isKmStale
import com.hasancbngl.carreminderapp.core.domain.tracking.mtvDueDate
import com.hasancbngl.carreminderapp.core.domain.tracking.trackedItems
import com.hasancbngl.carreminderapp.core.domain.util.Result
import com.hasancbngl.carreminderapp.core.presentation.snackbar.SnackbarController
import com.hasancbngl.carreminderapp.core.presentation.snackbar.SnackbarMessage
import com.hasancbngl.carreminderapp.core.presentation.tracking.titleUiText
import com.hasancbngl.carreminderapp.core.presentation.util.UiText
import com.hasancbngl.carreminderapp.core.presentation.util.toKmOrNull
import com.hasancbngl.carreminderapp.core.presentation.util.toUiText
import com.hasancbngl.carreminderapp.feature.cardetail.domain.markDone
import com.hasancbngl.carreminderapp.feature.cardetail.domain.nextDuePreview
import com.hasancbngl.carreminderapp.feature.cardetail.domain.validateMarkDone
import com.hasancbngl.carreminderapp.feature.cardetail.presentation.generated.resources.Res
import com.hasancbngl.carreminderapp.feature.cardetail.presentation.generated.resources.done_inspection
import com.hasancbngl.carreminderapp.feature.cardetail.presentation.generated.resources.done_insurance
import com.hasancbngl.carreminderapp.feature.cardetail.presentation.generated.resources.done_kasko
import com.hasancbngl.carreminderapp.feature.cardetail.presentation.generated.resources.done_mtv
import com.hasancbngl.carreminderapp.feature.cardetail.presentation.generated.resources.done_oil
import com.hasancbngl.carreminderapp.core.domain.car.Car
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.datetime.TimeZone
import kotlinx.datetime.todayIn
import kotlin.time.Clock

/** Car detail with its tracked items and the mark-done sheet (prototype.js `screenDetail`). */
class CarDetailViewModel(
    savedStateHandle: SavedStateHandle,
    private val carRepository: CarRepository,
    private val snackbarController: SnackbarController,
    private val clock: Clock,
    private val timeZone: TimeZone,
) : ViewModel() {

    private val carId: Long = requireNotNull(savedStateHandle.get<Long>(CAR_ID_KEY))

    /** A mark-done sheet to open once the car is loaded (from a notification action). */
    private var pendingMarkDone: TrackedItemType? =
        savedStateHandle.get<String>(MARK_DONE_KEY)?.let { name -> TrackedItemType.entries.firstOrNull { it.name == name } }

    /** Open the km update sheet once loaded (from the "Update km" notification action). */
    private var pendingKmUpdate: Boolean = savedStateHandle.get<Boolean>(UPDATE_KM_KEY) == true
    private var kmSheetCounter = 0

    val sheetKm = TextFieldState()
    val sheetNote = TextFieldState()

    private val _state = MutableStateFlow(CarDetailState(carId = carId))
    val state = _state.asStateFlow()

    private val _events = Channel<CarDetailEvent>()
    val events = _events.receiveAsFlow()

    private var car: CarWithKm? = null

    init {
        viewModelScope.launch {
            carRepository.observeCar(carId).collect { stored ->
                if (stored == null) {
                    _events.send(CarDetailEvent.NotFound)
                } else {
                    car = stored
                    showCar(stored)
                    pendingMarkDone?.let {
                        pendingMarkDone = null
                        openSheet(it)
                    }
                    if (pendingKmUpdate) {
                        pendingKmUpdate = false
                        openKmSheet()
                    }
                }
            }
        }
        viewModelScope.launch {
            snapshotFlow { sheetKm.text.toString() }.collect { refreshPreview() }
        }
    }

    fun onAction(action: CarDetailAction) {
        when (action) {
            is CarDetailAction.OnMarkDoneClick -> openSheet(action.type)
            is CarDetailAction.OnDoneDateChange -> {
                _state.update { s -> s.copy(sheet = s.sheet?.copy(doneDate = action.date)) }
                refreshPreview()
            }
            CarDetailAction.OnSheetSave -> saveSheet()
            CarDetailAction.OnSheetDismiss -> _state.update { it.copy(sheet = null) }
            CarDetailAction.OnUpdateKmClick -> openKmSheet()
            CarDetailAction.OnKmSheetDismiss -> _state.update { it.copy(kmSheetSession = null) }
        }
    }

    private fun showCar(stored: CarWithKm) {
        val today = clock.todayIn(timeZone)
        val items = trackedItems(stored, today)
        val lastDate = stored.latestKmEntry?.date
        _state.update { s ->
            s.copy(
                isLoading = false,
                plate = stored.car.plate,
                name = stored.car.name,
                today = today,
                currentKm = currentKm(stored.car, stored.kmEntries),
                lastKmDate = lastDate,
                isKmStale = lastDate != null && isKmStale(lastDate, today),
                oil = items.filterIsInstance<OilChangeItem>().single(),
                items = items.filterNot { it is OilChangeItem },
                hasKasko = stored.car.kaskoEndDate != null,
                isMtvEnabled = mtvDueDate(stored.car) != null,
                sheet = s.sheet?.let { sheet ->
                    items.firstOrNull { it.type == sheet.item.type }?.let { sheet.copy(item = it) }
                },
            )
        }
    }

    private fun openKmSheet() {
        _state.update { it.copy(sheet = null, kmSheetSession = ++kmSheetCounter) }
    }

    private fun openSheet(type: TrackedItemType) {
        val stored = car ?: return
        val state = _state.value
        val item = (state.items + listOfNotNull(state.oil)).firstOrNull { it.type == type } ?: return
        if (type == TrackedItemType.OIL_CHANGE) {
            sheetKm.setTextAndPlaceCursorAtEnd(state.currentKm.toString())
        } else {
            sheetKm.clearText()
        }
        sheetNote.clearText()
        val today = state.today
        _state.update {
            it.copy(
                sheet = MarkDoneSheetUi(
                    item = item,
                    doneDate = today,
                    nextDue = nextDuePreview(stored.car, state.currentKm, type, today, sheetKm.text.toKmOrNull()),
                ),
            )
        }
    }

    private fun refreshPreview() {
        val stored = car ?: return
        _state.update { s ->
            val sheet = s.sheet ?: return@update s
            s.copy(
                sheet = sheet.copy(
                    nextDue = nextDuePreview(stored.car, s.currentKm, sheet.item.type, sheet.doneDate, sheetKm.text.toKmOrNull()),
                ),
            )
        }
    }

    private fun saveSheet() {
        val stored = car ?: return
        val state = _state.value
        val sheet = state.sheet ?: return
        if (sheet.isSaving) return
        val type = sheet.item.type
        val km = sheetKm.text.toKmOrNull()
        val errors = validateMarkDone(stored.car, type, sheet.doneDate, km, clock.todayIn(timeZone))
        if (!errors.isEmpty) {
            _state.update { it.copy(sheet = sheet.copy(errors = errors)) }
            return
        }
        _state.update { it.copy(sheet = sheet.copy(isSaving = true, errors = errors)) }
        viewModelScope.launch {
            val snapshot = (carRepository.snapshot(carId) as? Result.Success)?.data
            val (updated, record) = markDone(stored.car, state.currentKm, type, sheet.doneDate, km, sheetNote.text.toString())
            when (val result = carRepository.markDone(updated, record)) {
                is Result.Success -> {
                    _state.update { it.copy(sheet = null) }
                    snackbarController.show(
                        SnackbarMessage(
                            text = doneMessage(type, updated, record.type.titleUiText()),
                            undo = snapshot?.let { { carRepository.restore(it) } },
                        ),
                    )
                }
                is Result.Error -> {
                    _state.update { s -> s.copy(sheet = s.sheet?.copy(isSaving = false)) }
                    snackbarController.show(SnackbarMessage(result.error.toUiText()))
                }
            }
        }
    }

    private fun doneMessage(type: TrackedItemType, updated: Car, title: UiText): UiText = when (type) {
        TrackedItemType.INSURANCE -> UiText.Resource(Res.string.done_insurance, arrayOf(UiText.ShortDate(updated.insuranceEndDate)))
        TrackedItemType.KASKO -> UiText.Resource(
            Res.string.done_kasko,
            arrayOf(UiText.ShortDate(requireNotNull(updated.kaskoEndDate))),
        )
        TrackedItemType.VEHICLE_INSPECTION ->
            UiText.Resource(Res.string.done_inspection, arrayOf(UiText.ShortDate(updated.nextInspectionDate)))
        TrackedItemType.MTV -> UiText.Resource(
            Res.string.done_mtv,
            arrayOf(title, UiText.ShortDate(requireNotNull(updated.mtvNextDueDate))),
        )
        TrackedItemType.OIL_CHANGE -> UiText.Resource(
            Res.string.done_oil,
            arrayOf(UiText.Grouped(updated.lastOilChangeKm + updated.oilChangeIntervalKm)),
        )
    }

    companion object {
        const val CAR_ID_KEY = "carId"
        const val MARK_DONE_KEY = "markDone"
        const val UPDATE_KM_KEY = "updateKm"
    }
}
