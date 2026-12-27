package com.hasancbngl.carreminderapp.feature.settings.presentation

import app.cash.turbine.test
import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isFalse
import assertk.assertions.isTrue
import com.hasancbngl.carreminderapp.core.domain.settings.AppLanguage
import com.hasancbngl.carreminderapp.core.domain.settings.AppSettings
import com.hasancbngl.carreminderapp.core.testing.FakeSettings
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.datetime.LocalTime
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test

class SettingsViewModelTest {

    @BeforeTest
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun showsTheSavedSettingsOnceLoaded() = runTest {
        val vm = SettingsViewModel(FakeSettings(AppSettings(AppLanguage.TURKISH, LocalTime(8, 15))))
        assertThat(vm.state.value.isLoading).isTrue()

        vm.state.test {
            val state = expectMostRecentItem()
            assertThat(state.isLoading).isFalse()
            assertThat(state.language).isEqualTo(AppLanguage.TURKISH)
            assertThat(state.notificationTime).isEqualTo(LocalTime(8, 15))
        }
    }

    @Test
    fun choosingALanguageAndATimeSavesThem() = runTest {
        val settings = FakeSettings()
        val vm = SettingsViewModel(settings)

        vm.state.test {
            vm.onAction(SettingsAction.OnLanguageSelect(AppLanguage.ENGLISH))
            vm.onAction(SettingsAction.OnNotificationTimeChange(LocalTime(0, 0)))
            val state = expectMostRecentItem()
            assertThat(state.language).isEqualTo(AppLanguage.ENGLISH)
            assertThat(state.notificationTime).isEqualTo(LocalTime(0, 0))
        }
        assertThat(settings.settings.value.language).isEqualTo(AppLanguage.ENGLISH)
    }
}
