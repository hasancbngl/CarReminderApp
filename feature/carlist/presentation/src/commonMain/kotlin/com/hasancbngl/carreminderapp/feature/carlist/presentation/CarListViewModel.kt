package com.hasancbngl.carreminderapp.feature.carlist.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hasancbngl.carreminderapp.core.domain.car.CarRepository
import com.hasancbngl.carreminderapp.core.domain.car.CarWithKm
import com.hasancbngl.carreminderapp.core.domain.tracking.ItemStatus
import com.hasancbngl.carreminderapp.core.domain.tracking.URGENCY
import com.hasancbngl.carreminderapp.core.domain.tracking.isKmStale
import com.hasancbngl.carreminderapp.core.domain.tracking.trackedItems
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.todayIn
import kotlin.time.Clock

/** Cars sorted overdue first, then by days left; each shows its most urgent item. */
class CarListViewModel(
    carRepository: CarRepository,
    private val clock: Clock,
    private val timeZone: TimeZone,
) : ViewModel() {

    val state: StateFlow<CarListState> = carRepository.observeCars()
        .map { cars -> cars.toState(clock.todayIn(timeZone)) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), CarListState())
}

internal fun List<CarWithKm>.toState(today: LocalDate): CarListState {
    val itemsPerCar = map { it to trackedItems(it, today) }
    val allItems = itemsPerCar.flatMap { it.second }
    val cards = itemsPerCar
        .sortedWith { a, b -> URGENCY.compare(a.second.first(), b.second.first()) }
        .map { (car, items) ->
            CarCardUi(
                id = car.car.id,
                plate = car.car.plate,
                name = car.car.name,
                urgentItem = items.first(),
                staleKmDate = car.latestKmEntry?.date?.takeIf { isKmStale(it, today) },
            )
        }
    return CarListState(
        isLoading = false,
        cars = cards,
        today = today,
        overdueCount = allItems.count { it.status == ItemStatus.OVERDUE },
        dueSoonCount = allItems.count { it.status == ItemStatus.DUE_SOON },
    )
}
