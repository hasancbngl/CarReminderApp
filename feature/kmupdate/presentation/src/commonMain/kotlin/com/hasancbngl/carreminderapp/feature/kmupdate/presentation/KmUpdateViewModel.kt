package com.hasancbngl.carreminderapp.feature.kmupdate.presentation

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hasancbngl.carreminderapp.core.domain.car.CarRepository
import com.hasancbngl.carreminderapp.core.domain.km.KmEntry
import com.hasancbngl.carreminderapp.core.domain.tracking.currentKm
import com.hasancbngl.carreminderapp.core.domain.util.Result
import com.hasancbngl.carreminderapp.core.presentation.snackbar.SnackbarController
import com.hasancbngl.carreminderapp.core.presentation.snackbar.SnackbarMessage
import com.hasancbngl.carreminderapp.core.presentation.util.UiText
import com.hasancbngl.carreminderapp.core.presentation.util.toKmOrNull
import com.hasancbngl.carreminderapp.core.presentation.util.toUiText
import com.hasancbngl.carreminderapp.feature.kmupdate.domain.KmUpdateError
import com.hasancbngl.carreminderapp.feature.kmupdate.domain.validateKmUpdate
import com.hasancbngl.carreminderapp.feature.kmupdate.presentation.generated.resources.Res
import com.hasancbngl.carreminderapp.feature.kmupdate.presentation.generated.resources.km_updated
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.datetime.TimeZone
import kotlinx.datetime.todayIn
import kotlin.time.Clock

/**
 * @property currentKm the highest km so far (placeholder and lower bound).
 * @property lastEntry the newest km entry, shown as "Last entry: … on …".
 */
@Immutable
data class KmUpdateState(
    val isLoading: Boolean = true,
    val plate: String = "",
    val name: String = "",
    val currentKm: Int = 0,
    val lastEntry: KmEntry? = null,
    val error: KmUpdateError? = null,
    val isSaving: Boolean = false,
)

sealed interface KmUpdateAction {
    data object OnSaveClick : KmUpdateAction
}

sealed interface KmUpdateEvent {
    data object Saved : KmUpdateEvent
}

/** The km update sheet for [carId]: saves today's km (a same-day entry is overwritten). */
class KmUpdateViewModel(
    private val carId: Long,
    private val carRepository: CarRepository,
    private val snackbarController: SnackbarController,
    private val clock: Clock,
    private val timeZone: TimeZone,
) : ViewModel() {

    val km = TextFieldState()

    private val _state = MutableStateFlow(KmUpdateState())
    val state = _state.asStateFlow()

    private val _events = Channel<KmUpdateEvent>()
    val events = _events.receiveAsFlow()

    init {
        viewModelScope.launch {
            carRepository.observeCar(carId).collect { car ->
                if (car != null) {
                    _state.update {
                        it.copy(
                            isLoading = false,
                            plate = car.car.plate,
                            name = car.car.name,
                            currentKm = currentKm(car.car, car.kmEntries),
                            lastEntry = car.latestKmEntry,
                        )
                    }
                }
            }
        }
    }

    fun onAction(action: KmUpdateAction) {
        when (action) {
            KmUpdateAction.OnSaveClick -> save()
        }
    }

    private fun save() {
        val state = _state.value
        if (state.isLoading || state.isSaving) return
        val value = km.text.toKmOrNull()
        val error = validateKmUpdate(value, state.currentKm.takeIf { state.lastEntry != null })
        _state.update { it.copy(error = error) }
        if (error != null || value == null) return
        _state.update { it.copy(isSaving = true) }
        viewModelScope.launch {
            val snapshot = (carRepository.snapshot(carId) as? Result.Success)?.data
            when (val result = carRepository.saveKm(carId, value, clock.todayIn(timeZone))) {
                is Result.Success -> {
                    snackbarController.show(
                        SnackbarMessage(
                            text = UiText.Resource(Res.string.km_updated, arrayOf(UiText.Grouped(value))),
                            undo = snapshot?.let { { carRepository.restore(it) } },
                        ),
                    )
                    _events.send(KmUpdateEvent.Saved)
                }
                is Result.Error -> {
                    _state.update { it.copy(isSaving = false) }
                    snackbarController.show(SnackbarMessage(result.error.toUiText()))
                }
            }
        }
    }
}
