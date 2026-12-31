package com.hasancbngl.carreminderapp.core.data.settings

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import assertk.assertThat
import assertk.assertions.isEqualTo
import com.hasancbngl.carreminderapp.core.domain.settings.AppLanguage
import com.hasancbngl.carreminderapp.core.domain.settings.AppSettings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalTime
import kotlin.test.Test

/** In-memory DataStore: no file I/O. */
private class FakePreferencesDataStore(initial: Preferences = emptyPreferences()) : DataStore<Preferences> {
    val state = MutableStateFlow(initial)
    override val data: Flow<Preferences> get() = state

    override suspend fun updateData(transform: suspend (t: Preferences) -> Preferences): Preferences =
        transform(state.value).also { state.value = it }
}

class DataStoreSettingsDataSourceTest {

    private fun prefs(block: MutablePreferences.() -> Unit): Preferences =
        emptyPreferences().toMutablePreferences().apply(block)

    @Test
    fun emptyStoreGivesTheDefaults() = runTest {
        val source = DataStoreSettingsDataSource(FakePreferencesDataStore())

        assertThat(source.observeSettings().first()).isEqualTo(AppSettings())
        assertThat(AppSettings().notificationTime).isEqualTo(LocalTime(10, 0))
    }

    @Test
    fun writtenValuesAreReadBack() = runTest {
        val source = DataStoreSettingsDataSource(FakePreferencesDataStore())

        source.setLanguage(AppLanguage.TURKISH)
        source.setNotificationTime(LocalTime(23, 59))
        source.setNotificationPermissionAsked()
        source.setOnboardingCompleted()

        assertThat(source.observeSettings().first()).isEqualTo(
            AppSettings(
                AppLanguage.TURKISH,
                LocalTime(23, 59),
                notificationPermissionAsked = true,
                onboardingCompleted = true,
            ),
        )
    }

    @Test
    fun onboardingIsNotCompletedUntilWrittenAndStaysCompleted() = runTest {
        val source = DataStoreSettingsDataSource(FakePreferencesDataStore())
        assertThat(source.observeSettings().first().onboardingCompleted).isEqualTo(false)

        source.setOnboardingCompleted()
        source.setOnboardingCompleted()

        assertThat(source.observeSettings().first().onboardingCompleted).isEqualTo(true)
    }

    @Test
    fun midnightIsStoredAndReadAsMidnight() = runTest {
        val source = DataStoreSettingsDataSource(FakePreferencesDataStore())

        source.setNotificationTime(LocalTime(0, 0))

        assertThat(source.observeSettings().first().notificationTime).isEqualTo(LocalTime(0, 0))
    }

    @Test
    fun corruptOrUnknownValuesFallBackToDefaults() = runTest {
        val store = FakePreferencesDataStore(
            prefs {
                this[stringPreferencesKey("language")] = "KLINGON"
                this[intPreferencesKey("notification_minute_of_day")] = 24 * 60
            },
        )

        assertThat(DataStoreSettingsDataSource(store).observeSettings().first()).isEqualTo(AppSettings())
    }

    @Test
    fun aFailingReadFallsBackToDefaults() = runTest {
        val broken = object : DataStore<Preferences> {
            override val data: Flow<Preferences> = flow { throw IllegalStateException("corrupt file") }
            override suspend fun updateData(transform: suspend (t: Preferences) -> Preferences) = error("unused")
        }

        assertThat(DataStoreSettingsDataSource(broken).observeSettings().first()).isEqualTo(AppSettings())
    }
}
