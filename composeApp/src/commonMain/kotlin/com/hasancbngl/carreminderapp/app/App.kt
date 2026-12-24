package com.hasancbngl.carreminderapp.app

import androidx.compose.runtime.Composable
import com.hasancbngl.carreminderapp.app.navigation.AppNavHost

/**
 * Root composable shared by Android and iOS.
 * Theme and screens come from `:core:designsystem` and the feature modules once they are built
 * from design/system — nothing is rendered until then.
 */
@Composable
fun App() {
    AppNavHost()
}
