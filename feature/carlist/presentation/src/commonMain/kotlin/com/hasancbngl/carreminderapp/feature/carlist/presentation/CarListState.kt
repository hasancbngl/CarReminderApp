package com.hasancbngl.carreminderapp.feature.carlist.presentation

import androidx.compose.runtime.Immutable
import com.hasancbngl.carreminderapp.core.domain.tracking.TrackedItem
import kotlinx.datetime.LocalDate

/**
 * One car card: the car and its most urgent item.
 *
 * @property staleKmDate date of the last km entry when it is more than 14 days old (the nudge).
 */
@Immutable
data class CarCardUi(
    val id: Long,
    val plate: String,
    val name: String,
    val urgentItem: TrackedItem,
    val staleKmDate: LocalDate?,
)

/**
 * @property isLoading `true` until the cars were read once; neither the list nor the empty
 * state shows before that.
 * @property overdueCount / [dueSoonCount] count items across all cars, for the summary line.
 */
@Immutable
data class CarListState(
    val isLoading: Boolean = true,
    val cars: List<CarCardUi> = emptyList(),
    val today: LocalDate = LocalDate(1970, 1, 1),
    val overdueCount: Int = 0,
    val dueSoonCount: Int = 0,
)
