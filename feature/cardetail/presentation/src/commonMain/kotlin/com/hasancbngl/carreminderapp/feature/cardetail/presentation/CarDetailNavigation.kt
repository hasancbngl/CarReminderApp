package com.hasancbngl.carreminderapp.feature.cardetail.presentation

import androidx.compose.runtime.Composable
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import kotlinx.serialization.Serializable

/**
 * @property markDone name of a `TrackedItemType` whose mark-done sheet opens right away
 * (the "Mark done" notification action), or `null`.
 * @property updateKm open the km update sheet right away (the "Update km" notification action).
 */
@Serializable
data class CarDetailRoute(val carId: Long, val markDone: String? = null, val updateKm: Boolean = false)

fun NavGraphBuilder.carDetailGraph(
    onBack: () -> Unit,
    onHistoryClick: (Long) -> Unit,
    onEditClick: (Long) -> Unit,
    kmUpdateSheet: @Composable (carId: Long, sessionKey: Int, onDismiss: () -> Unit) -> Unit,
) {
    composable<CarDetailRoute> {
        CarDetailRoot(
            onBack = onBack,
            onHistoryClick = onHistoryClick,
            onEditClick = onEditClick,
            kmUpdateSheet = kmUpdateSheet,
        )
    }
}
