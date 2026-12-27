package com.hasancbngl.carreminderapp.feature.settings.presentation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import kotlinx.serialization.Serializable

@Serializable
data object SettingsRoute

fun NavGraphBuilder.settingsGraph(onBack: () -> Unit) {
    composable<SettingsRoute> { SettingsRoot(onBack = onBack) }
}
