package com.hasancbngl.carreminderapp.feature.history.presentation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import kotlinx.serialization.Serializable

@Serializable
data class HistoryRoute(val carId: Long)

fun NavGraphBuilder.historyGraph(onBack: () -> Unit) {
    composable<HistoryRoute> { HistoryRoot(onBack = onBack) }
}
