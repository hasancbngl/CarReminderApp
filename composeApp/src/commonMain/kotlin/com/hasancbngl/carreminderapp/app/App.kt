package com.hasancbngl.carreminderapp.app

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.rememberNavController
import com.hasancbngl.carreminderapp.app.locale.ProvideAppLocale
import com.hasancbngl.carreminderapp.app.navigation.AppNavHost
import com.hasancbngl.carreminderapp.app.permission.NotificationPermissionPrompt
import com.hasancbngl.carreminderapp.composeapp.generated.resources.Res
import com.hasancbngl.carreminderapp.composeapp.generated.resources.app_name
import com.hasancbngl.carreminderapp.composeapp.generated.resources.app_tagline
import com.hasancbngl.carreminderapp.core.designsystem.component.BrandSplash
import com.hasancbngl.carreminderapp.core.designsystem.theme.AppTheme
import com.hasancbngl.carreminderapp.feature.onboarding.presentation.OnboardingRoot
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

/**
 * Root composable shared by Android and iOS.
 * Theme comes from `:core:designsystem`; screens come from the feature modules.
 * First launch: the branded hold while settings load, then onboarding, then the app with the
 * notification rationale.
 */
@Composable
fun App() {
    val viewModel: AppViewModel = koinViewModel()
    val state by viewModel.state.collectAsStateWithLifecycle()
    // Outside the locale provider, so a language change keeps the back stack.
    val navController = rememberNavController()
    if (!state.isLoaded) {
        // Settings aren't read yet, so this follows the device language.
        AppTheme { BrandSplash(appName = stringResource(Res.string.app_name), tagline = stringResource(Res.string.app_tagline)) }
        return
    }
    ProvideAppLocale(state.language) {
        AppTheme {
            if (state.showOnboarding) {
                OnboardingRoot()
            } else {
                AppNavHost(navController = navController)
                NotificationPermissionPrompt(state = state, onAction = viewModel::onAction)
            }
        }
    }
}
