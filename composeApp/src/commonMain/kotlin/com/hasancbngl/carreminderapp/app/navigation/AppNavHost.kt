package com.hasancbngl.carreminderapp.app.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.rememberNavController
import com.hasancbngl.carreminderapp.feature.carlist.presentation.CarListRoute
import com.hasancbngl.carreminderapp.feature.carlist.presentation.carListGraph

@Composable
fun AppNavHost(modifier: Modifier = Modifier) {
    val navController = rememberNavController()
    NavHost(
        navController = navController,
        startDestination = CarListRoute,
        modifier = modifier,
    ) {
        carListGraph(
            onAddCarClick = { },
            onCarClick = { },
            onSettingsClick = { },
        )
    }
}
