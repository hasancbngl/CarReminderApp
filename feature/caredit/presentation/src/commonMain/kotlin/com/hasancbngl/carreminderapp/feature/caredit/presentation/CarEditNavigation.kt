package com.hasancbngl.carreminderapp.feature.caredit.presentation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import kotlinx.serialization.Serializable

/** Add car when [carId] is [CarEditViewModel.NEW_CAR_ID], Edit car otherwise. */
@Serializable
data class CarEditRoute(val carId: Long = CarEditViewModel.NEW_CAR_ID)

fun NavGraphBuilder.carEditGraph(
    onClose: () -> Unit,
    onDeleted: () -> Unit,
) {
    composable<CarEditRoute> {
        CarEditRoot(onClose = onClose, onDeleted = onDeleted)
    }
}
