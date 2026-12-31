package com.hasancbngl.carreminderapp.app

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hasancbngl.carreminderapp.composeapp.generated.resources.Res
import com.hasancbngl.carreminderapp.composeapp.generated.resources.reminders_on
import com.hasancbngl.carreminderapp.core.domain.settings.AppLanguage
import com.hasancbngl.carreminderapp.core.domain.settings.AppSettings
import com.hasancbngl.carreminderapp.core.domain.settings.SettingsLocalDataSource
import com.hasancbngl.carreminderapp.core.presentation.snackbar.SnackbarController
import com.hasancbngl.carreminderapp.core.presentation.snackbar.SnackbarMessage
import com.hasancbngl.carreminderapp.core.presentation.util.UiText
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalTime

/**
 * @property isLoaded `false` until the settings were read; nothing is asked before that.
 * @property showOnboarding the first-launch carousel is shown instead of the app.
 * @property showRationale the first-launch "Get reminders?" dialog is open (only after onboarding).
 */
data class AppState(
    val isLoaded: Boolean = false,
    val showOnboarding: Boolean = false,
    val showRationale: Boolean = false,
    val notificationTime: LocalTime = AppSettings.DEFAULT_NOTIFICATION_TIME,
    val language: AppLanguage = AppLanguage.DEVICE,
)

sealed interface AppAction {
    /** The OS needs no prompt (Android 12 and lower, or already granted). */
    data object OnPermissionNotNeeded : AppAction
    data object OnRationaleNotNow : AppAction

    /** Continue was tapped: the system prompt is being shown. */
    data object OnRationaleContinue : AppAction
    data class OnPermissionResult(val granted: Boolean) : AppAction
}

/** App-wide state: first-launch onboarding, the notification prompt and the language override. */
class AppViewModel(
    private val settings: SettingsLocalDataSource,
    private val snackbarController: SnackbarController,
) : ViewModel() {

    /** Once answered (or the system prompt is up) the rationale stays closed this session. */
    private val promptHandled = MutableStateFlow(false)

    val state: StateFlow<AppState> = combine(settings.observeSettings(), promptHandled) { s, handled ->
        AppState(
            isLoaded = true,
            showOnboarding = !s.onboardingCompleted,
            showRationale = s.onboardingCompleted && !s.notificationPermissionAsked && !handled,
            notificationTime = s.notificationTime,
            language = s.language,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AppState())

    fun onAction(action: AppAction) {
        when (action) {
            AppAction.OnPermissionNotNeeded, AppAction.OnRationaleNotNow -> markAsked()
            AppAction.OnRationaleContinue -> promptHandled.value = true
            is AppAction.OnPermissionResult -> {
                markAsked()
                if (action.granted) snackbarController.show(SnackbarMessage(UiText.Resource(Res.string.reminders_on)))
            }
        }
    }

    private fun markAsked() {
        promptHandled.value = true
        viewModelScope.launch { settings.setNotificationPermissionAsked() }
    }
}
