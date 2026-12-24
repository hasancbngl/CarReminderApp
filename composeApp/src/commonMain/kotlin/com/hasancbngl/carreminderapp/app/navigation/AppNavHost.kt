package com.hasancbngl.carreminderapp.app.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import kotlinx.serialization.Serializable

/** Temporary start destination. Replaced by the car list route when :feature:carlist is built. */
@Serializable
internal data object PlaceholderRoute

@Composable
fun AppNavHost(modifier: Modifier = Modifier) {
    val navController = rememberNavController()
    NavHost(
        navController = navController,
        startDestination = PlaceholderRoute,
        modifier = modifier,
    ) {
        composable<PlaceholderRoute> { }
    }
}
