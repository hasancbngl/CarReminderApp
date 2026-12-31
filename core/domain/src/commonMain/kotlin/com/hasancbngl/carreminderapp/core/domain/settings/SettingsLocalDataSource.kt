package com.hasancbngl.carreminderapp.core.domain.settings

import kotlinx.coroutines.flow.Flow
import kotlinx.datetime.LocalTime

/** On-device storage of [AppSettings]. Missing or unreadable values fall back to the defaults. */
interface SettingsLocalDataSource {
    fun observeSettings(): Flow<AppSettings>

    suspend fun setLanguage(language: AppLanguage)

    suspend fun setNotificationTime(time: LocalTime)

    suspend fun setNotificationPermissionAsked()

    suspend fun setOnboardingCompleted()
}
