package com.hasancbngl.carreminderapp.feature.onboarding.presentation

import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isFalse
import assertk.assertions.isTrue
import com.hasancbngl.carreminderapp.core.testing.FakeSettings
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test

class OnboardingViewModelTest {

    @BeforeTest
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun openingTheCarouselSavesNothing() {
        val settings = FakeSettings()
        val vm = OnboardingViewModel(settings)

        assertThat(vm.state.value.isFinishing).isFalse()
        assertThat(settings.onboardingCompletedWrites).isEqualTo(0)
        assertThat(settings.settings.value.onboardingCompleted).isFalse()
    }

    @Test
    fun getStartedSavesThatOnboardingIsDoneAndShowsFinishing() = runTest {
        val settings = FakeSettings()
        val vm = OnboardingViewModel(settings)

        vm.onAction(OnboardingAction.OnGetStartedClick)

        assertThat(vm.state.value.isFinishing).isTrue()
        assertThat(settings.settings.value.onboardingCompleted).isTrue()
    }

    @Test
    fun aDoubleTapOnGetStartedSavesOnlyOnce() = runTest {
        val settings = FakeSettings()
        val vm = OnboardingViewModel(settings)

        vm.onAction(OnboardingAction.OnGetStartedClick)
        vm.onAction(OnboardingAction.OnGetStartedClick)

        assertThat(settings.onboardingCompletedWrites).isEqualTo(1)
    }
}
