package com.hasancbngl.carreminderapp.feature.carlist.presentation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import kotlinx.serialization.Serializable

@Serializable
data object CarListRoute

/** The home screen. Every destination it opens belongs to another feature, so all are callbacks. */
fun NavGraphBuilder.carListGraph(
    onAddCarClick: () -> Unit,
    onCarClick: (Long) -> Unit,
    onSettingsClick: () -> Unit,
) {
    composable<CarListRoute> {
        CarListRoot(onAddCarClick = onAddCarClick, onCarClick = onCarClick, onSettingsClick = onSettingsClick)
    }
}
