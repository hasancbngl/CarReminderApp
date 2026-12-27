package com.hasancbngl.carreminderapp.feature.settings.presentation

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hasancbngl.carreminderapp.core.domain.settings.AppLanguage
import com.hasancbngl.carreminderapp.core.domain.settings.AppSettings
import com.hasancbngl.carreminderapp.core.domain.settings.SettingsLocalDataSource
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalTime

@Immutable
data class SettingsState(
    val isLoading: Boolean = true,
    val language: AppLanguage = AppLanguage.DEVICE,
    val notificationTime: LocalTime = AppSettings.DEFAULT_NOTIFICATION_TIME,
)

sealed interface SettingsAction {
    data class OnLanguageSelect(val language: AppLanguage) : SettingsAction
    data class OnNotificationTimeChange(val time: LocalTime) : SettingsAction
}

/** Language override and notification time; both are saved right away. */
class SettingsViewModel(
    private val settings: SettingsLocalDataSource,
) : ViewModel() {

    val state: StateFlow<SettingsState> = settings.observeSettings()
        .map { SettingsState(isLoading = false, language = it.language, notificationTime = it.notificationTime) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SettingsState())

    fun onAction(action: SettingsAction) {
        viewModelScope.launch {
            when (action) {
                is SettingsAction.OnLanguageSelect -> settings.setLanguage(action.language)
                is SettingsAction.OnNotificationTimeChange -> settings.setNotificationTime(action.time)
            }
        }
    }
}
