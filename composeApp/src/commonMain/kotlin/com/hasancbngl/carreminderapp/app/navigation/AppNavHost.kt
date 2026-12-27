package com.hasancbngl.carreminderapp.app.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.hasancbngl.carreminderapp.app.deeplink.DeepLink
import com.hasancbngl.carreminderapp.app.deeplink.DeepLinks
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import com.hasancbngl.carreminderapp.feature.carlist.presentation.CarListRoute
import com.hasancbngl.carreminderapp.feature.carlist.presentation.carListGraph
import com.hasancbngl.carreminderapp.feature.cardetail.presentation.CarDetailRoute
import com.hasancbngl.carreminderapp.feature.cardetail.presentation.carDetailGraph
import com.hasancbngl.carreminderapp.feature.caredit.presentation.CarEditRoute
import com.hasancbngl.carreminderapp.feature.caredit.presentation.carEditGraph
import com.hasancbngl.carreminderapp.feature.history.presentation.HistoryRoute
import com.hasancbngl.carreminderapp.feature.history.presentation.historyGraph
import com.hasancbngl.carreminderapp.feature.kmupdate.presentation.KmUpdateRoot
import com.hasancbngl.carreminderapp.feature.settings.presentation.SettingsRoute
import com.hasancbngl.carreminderapp.feature.settings.presentation.settingsGraph

@Composable
fun AppNavHost(navController: NavHostController, modifier: Modifier = Modifier) {
    val deepLink by DeepLinks.pending.collectAsState()
    NavHost(
        navController = navController,
        startDestination = CarListRoute,
        modifier = modifier,
    ) {
        carListGraph(
            onAddCarClick = { navController.navigate(CarEditRoute()) },
            onCarClick = { navController.navigate(CarDetailRoute(it)) },
            onSettingsClick = { navController.navigate(SettingsRoute) },
        )
        carDetailGraph(
            onBack = { navController.popBackStack() },
            onHistoryClick = { navController.navigate(HistoryRoute(it)) },
            onEditClick = { navController.navigate(CarEditRoute(it)) },
            kmUpdateSheet = { carId, session, onDismiss -> KmUpdateRoot(carId, session, onDismiss) },
        )
        historyGraph(onBack = { navController.popBackStack() })
        settingsGraph(onBack = { navController.popBackStack() })
        carEditGraph(
            onClose = { navController.popBackStack() },
            onDeleted = { navController.popBackStack(CarListRoute, inclusive = false) },
        )
    }
    // A tapped notification: open its screen on top of the car list.
    LaunchedEffect(deepLink) {
        val link = deepLink ?: return@LaunchedEffect
        navController.popBackStack(CarListRoute, inclusive = false)
        if (link is DeepLink.CarDetail) {
            navController.navigate(CarDetailRoute(link.carId, link.markDone?.name, link.updateKm))
        }
        DeepLinks.consume()
    }
}
