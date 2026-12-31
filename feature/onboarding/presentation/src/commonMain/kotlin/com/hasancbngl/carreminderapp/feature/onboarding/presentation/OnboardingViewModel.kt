package com.hasancbngl.carreminderapp.feature.onboarding.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hasancbngl.carreminderapp.core.domain.settings.SettingsLocalDataSource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** @property isFinishing "Get started" was tapped; the app swaps to the car list once it's saved. */
data class OnboardingState(
    val isFinishing: Boolean = false,
)

sealed interface OnboardingAction {
    data object OnGetStartedClick : OnboardingAction
}

/**
 * First-launch carousel. The page index is UI state (`PagerState`); the only thing kept here is
 * finishing: saving that onboarding is done, once. The app observes that flag and moves on.
 */
class OnboardingViewModel(
    private val settings: SettingsLocalDataSource,
) : ViewModel() {

    private val _state = MutableStateFlow(OnboardingState())
    val state: StateFlow<OnboardingState> = _state.asStateFlow()

    fun onAction(action: OnboardingAction) {
        when (action) {
            OnboardingAction.OnGetStartedClick -> finish()
        }
    }

    private fun finish() {
        if (_state.value.isFinishing) return
        _state.update { it.copy(isFinishing = true) }
        viewModelScope.launch { settings.setOnboardingCompleted() }
    }
}
