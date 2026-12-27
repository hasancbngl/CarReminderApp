package com.hasancbngl.carreminderapp.feature.cardetail.presentation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import kotlinx.serialization.Serializable

/**
 * @property markDone name of a `TrackedItemType` whose mark-done sheet opens right away
 * (the "Mark done" notification action), or `null`.
 */
@Serializable
data class CarDetailRoute(val carId: Long, val markDone: String? = null)

fun NavGraphBuilder.carDetailGraph(
    onBack: () -> Unit,
    onHistoryClick: (Long) -> Unit,
    onEditClick: (Long) -> Unit,
    onUpdateKmClick: (Long) -> Unit,
) {
    composable<CarDetailRoute> {
        CarDetailRoot(
            onBack = onBack,
            onHistoryClick = onHistoryClick,
            onEditClick = onEditClick,
            onUpdateKmClick = onUpdateKmClick,
        )
    }
}
