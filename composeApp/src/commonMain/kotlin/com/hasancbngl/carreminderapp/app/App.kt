package com.hasancbngl.carreminderapp.app

import androidx.compose.runtime.Composable
import com.hasancbngl.carreminderapp.app.navigation.AppNavHost
import com.hasancbngl.carreminderapp.core.designsystem.theme.AppTheme

/**
 * Root composable shared by Android and iOS.
 * Theme comes from `:core:designsystem`; screens come from the feature modules.
 */
@Composable
fun App() {
    AppTheme {
        AppNavHost()
    }
}
