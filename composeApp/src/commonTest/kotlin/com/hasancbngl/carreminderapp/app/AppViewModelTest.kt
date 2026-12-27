package com.hasancbngl.carreminderapp.app

import app.cash.turbine.test
import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isFalse
import assertk.assertions.isTrue
import com.hasancbngl.carreminderapp.core.domain.settings.AppLanguage
import com.hasancbngl.carreminderapp.core.domain.settings.AppSettings
import com.hasancbngl.carreminderapp.core.domain.settings.SettingsLocalDataSource
import com.hasancbngl.carreminderapp.core.presentation.snackbar.SnackbarController
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.datetime.LocalTime
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test

class FakeSettings(initial: AppSettings = AppSettings()) : SettingsLocalDataSource {
    val settings = MutableStateFlow(initial)
    var askedWrites = 0
    override fun observeSettings(): Flow<AppSettings> = settings
    override suspend fun setLanguage(language: AppLanguage) = settings.update { it.copy(language = language) }
    override suspend fun setNotificationTime(time: LocalTime) = settings.update { it.copy(notificationTime = time) }
    override suspend fun setNotificationPermissionAsked() {
        askedWrites++
        settings.update { it.copy(notificationPermissionAsked = true) }
    }
}

class AppViewModelTest {

    private val dispatcher = UnconfinedTestDispatcher()
    private val snackbars = SnackbarController(TestScope(dispatcher))

    @BeforeTest
    fun setUp() = Dispatchers.setMain(dispatcher)

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun firstLaunchShowsTheRationaleWithTheSavedTime() = runTest {
        val vm = AppViewModel(FakeSettings(AppSettings(notificationTime = LocalTime(9, 30))), snackbars)

        vm.state.test {
            val state = expectMostRecentItem()
            assertThat(state.isLoaded).isTrue()
            assertThat(state.showRationale).isTrue()
            assertThat(state.notificationTime).isEqualTo(LocalTime(9, 30))
        }
    }

    @Test
    fun nothingIsShownBeforeTheSettingsAreRead() {
        val vm = AppViewModel(FakeSettings(), snackbars)

        assertThat(vm.state.value.showRationale).isFalse()
        assertThat(vm.state.value.isLoaded).isFalse()
    }

    @Test
    fun onceAskedTheRationaleNeverShowsAgain() = runTest {
        val vm = AppViewModel(FakeSettings(AppSettings(notificationPermissionAsked = true)), snackbars)

        vm.state.test { assertThat(expectMostRecentItem().showRationale).isFalse() }
    }

    @Test
    fun notNowClosesTheRationaleAndSavesThatItWasAsked() = runTest {
        val settings = FakeSettings()
        val vm = AppViewModel(settings, snackbars)

        vm.state.test {
            vm.onAction(AppAction.OnRationaleNotNow)
            assertThat(expectMostRecentItem().showRationale).isFalse()
        }
        assertThat(settings.settings.value.notificationPermissionAsked).isTrue()
    }

    @Test
    fun continueClosesTheRationaleButOnlyTheAnswerSavesIt() = runTest {
        val settings = FakeSettings()
        val vm = AppViewModel(settings, snackbars)

        vm.state.test {
            vm.onAction(AppAction.OnRationaleContinue)
            assertThat(expectMostRecentItem().showRationale).isFalse()
            assertThat(settings.askedWrites).isEqualTo(0)

            vm.onAction(AppAction.OnPermissionResult(granted = false))
            cancelAndIgnoreRemainingEvents()
        }
        assertThat(settings.askedWrites).isEqualTo(1)
    }

    @Test
    fun allowingShowsRemindersAreOnAndDenyingShowsNothing() = runTest {
        val vm = AppViewModel(FakeSettings(), snackbars)

        snackbars.messages.test {
            vm.onAction(AppAction.OnPermissionResult(granted = false))
            expectNoEvents()
            vm.onAction(AppAction.OnPermissionResult(granted = true))
            assertThat(awaitItem().undo == null).isTrue()
        }
    }

    @Test
    fun noPromptNeededIsSavedSilently() = runTest {
        val settings = FakeSettings()
        val vm = AppViewModel(settings, snackbars)

        snackbars.messages.test {
            vm.onAction(AppAction.OnPermissionNotNeeded)
            expectNoEvents()
        }
        assertThat(settings.settings.value.notificationPermissionAsked).isTrue()
    }
}
