package com.hasancbngl.carreminderapp.core.data.settings

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import co.touchlab.kermit.Logger
import com.hasancbngl.carreminderapp.core.domain.settings.AppLanguage
import com.hasancbngl.carreminderapp.core.domain.settings.AppSettings
import com.hasancbngl.carreminderapp.core.domain.settings.SettingsLocalDataSource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.datetime.LocalTime

class DataStoreSettingsDataSource(
    private val dataStore: DataStore<Preferences>,
) : SettingsLocalDataSource {

    override fun observeSettings(): Flow<AppSettings> = dataStore.data
        .catch { e ->
            Logger.e(e) { "Reading settings failed, using defaults" }
            emit(emptyPreferences())
        }
        .map { it.toAppSettings() }
        .distinctUntilChanged()

    override suspend fun setLanguage(language: AppLanguage) {
        dataStore.edit { it[LANGUAGE] = language.name }
    }

    override suspend fun setNotificationTime(time: LocalTime) {
        dataStore.edit { it[NOTIFICATION_MINUTE_OF_DAY] = time.hour * 60 + time.minute }
    }

    override suspend fun setNotificationPermissionAsked() {
        dataStore.edit { it[PERMISSION_ASKED] = true }
    }

    override suspend fun setOnboardingCompleted() {
        dataStore.edit { it[ONBOARDING_COMPLETED] = true }
    }

    private companion object {
        val LANGUAGE = stringPreferencesKey("language")
        val NOTIFICATION_MINUTE_OF_DAY = intPreferencesKey("notification_minute_of_day")
        val PERMISSION_ASKED = booleanPreferencesKey("notification_permission_asked")
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
    }

    private fun Preferences.toAppSettings(): AppSettings {
        val defaults = AppSettings()
        return AppSettings(
            language = this[LANGUAGE]
                ?.let { name -> AppLanguage.entries.firstOrNull { it.name == name } }
                ?: defaults.language,
            notificationTime = this[NOTIFICATION_MINUTE_OF_DAY]
                ?.takeIf { it in 0 until 24 * 60 }
                ?.let { LocalTime(it / 60, it % 60) }
                ?: defaults.notificationTime,
            notificationPermissionAsked = this[PERMISSION_ASKED] ?: defaults.notificationPermissionAsked,
            onboardingCompleted = this[ONBOARDING_COMPLETED] ?: defaults.onboardingCompleted,
        )
    }
}
