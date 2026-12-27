package com.hasancbngl.carreminderapp.app.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.rememberNavController
import com.hasancbngl.carreminderapp.feature.carlist.presentation.CarListRoute
import com.hasancbngl.carreminderapp.feature.carlist.presentation.carListGraph
import com.hasancbngl.carreminderapp.feature.cardetail.presentation.CarDetailRoute
import com.hasancbngl.carreminderapp.feature.cardetail.presentation.carDetailGraph
import com.hasancbngl.carreminderapp.feature.caredit.presentation.CarEditRoute
import com.hasancbngl.carreminderapp.feature.caredit.presentation.carEditGraph
import com.hasancbngl.carreminderapp.feature.history.presentation.HistoryRoute
import com.hasancbngl.carreminderapp.feature.history.presentation.historyGraph
import com.hasancbngl.carreminderapp.feature.kmupdate.presentation.KmUpdateRoot

@Composable
fun AppNavHost(modifier: Modifier = Modifier) {
    val navController = rememberNavController()
    NavHost(
        navController = navController,
        startDestination = CarListRoute,
        modifier = modifier,
    ) {
        carListGraph(
            onAddCarClick = { navController.navigate(CarEditRoute()) },
            onCarClick = { navController.navigate(CarDetailRoute(it)) },
            onSettingsClick = { },
        )
        carDetailGraph(
            onBack = { navController.popBackStack() },
            onHistoryClick = { navController.navigate(HistoryRoute(it)) },
            onEditClick = { navController.navigate(CarEditRoute(it)) },
            kmUpdateSheet = { carId, session, onDismiss -> KmUpdateRoot(carId, session, onDismiss) },
        )
        historyGraph(onBack = { navController.popBackStack() })
        carEditGraph(
            onClose = { navController.popBackStack() },
            onDeleted = { navController.popBackStack(CarListRoute, inclusive = false) },
        )
    }
}
