package com.hasancbngl.carreminderapp.app

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.hasancbngl.carreminderapp.app.navigation.AppNavHost
import com.hasancbngl.carreminderapp.app.permission.NotificationPermissionPrompt
import com.hasancbngl.carreminderapp.core.designsystem.theme.AppTheme
import org.koin.compose.viewmodel.koinViewModel

/**
 * Root composable shared by Android and iOS.
 * Theme comes from `:core:designsystem`; screens come from the feature modules.
 */
@Composable
fun App() {
    AppTheme {
        val viewModel: AppViewModel = koinViewModel()
        val state by viewModel.state.collectAsStateWithLifecycle()
        AppNavHost()
        NotificationPermissionPrompt(state = state, onAction = viewModel::onAction)
    }
}
