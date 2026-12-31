package com.hasancbngl.carreminderapp.core.testing

import com.hasancbngl.carreminderapp.core.domain.settings.AppLanguage
import com.hasancbngl.carreminderapp.core.domain.settings.AppSettings
import com.hasancbngl.carreminderapp.core.domain.settings.SettingsLocalDataSource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.datetime.LocalTime

class FakeSettings(initial: AppSettings = AppSettings()) : SettingsLocalDataSource {
    val settings = MutableStateFlow(initial)
    var permissionAskedWrites = 0
        private set
    var onboardingCompletedWrites = 0
        private set

    override fun observeSettings(): Flow<AppSettings> = settings

    override suspend fun setLanguage(language: AppLanguage) = settings.update { it.copy(language = language) }

    override suspend fun setNotificationTime(time: LocalTime) = settings.update { it.copy(notificationTime = time) }

    override suspend fun setNotificationPermissionAsked() {
        permissionAskedWrites++
        settings.update { it.copy(notificationPermissionAsked = true) }
    }

    override suspend fun setOnboardingCompleted() {
        onboardingCompletedWrites++
        settings.update { it.copy(onboardingCompleted = true) }
    }
}
