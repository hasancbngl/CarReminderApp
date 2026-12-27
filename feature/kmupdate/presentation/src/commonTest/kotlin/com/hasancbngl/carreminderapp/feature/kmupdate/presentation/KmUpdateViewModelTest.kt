package com.hasancbngl.carreminderapp.feature.kmupdate.presentation

import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import app.cash.turbine.test
import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEqualTo
import assertk.assertions.isFalse
import assertk.assertions.isNull
import com.hasancbngl.carreminderapp.core.domain.car.Car
import com.hasancbngl.carreminderapp.core.domain.car.InspectionInterval
import com.hasancbngl.carreminderapp.core.domain.km.KmEntry
import com.hasancbngl.carreminderapp.core.domain.util.DataError
import com.hasancbngl.carreminderapp.core.presentation.snackbar.SnackbarController
import com.hasancbngl.carreminderapp.core.testing.FakeCarRepository
import com.hasancbngl.carreminderapp.core.testing.FixedClock
import com.hasancbngl.carreminderapp.core.testing.PROTOTYPE_TODAY
import com.hasancbngl.carreminderapp.core.testing.TEST_TIME_ZONE
import com.hasancbngl.carreminderapp.feature.kmupdate.domain.KmUpdateError
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.datetime.LocalDate
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test

class KmUpdateViewModelTest {

    private val dispatcher = UnconfinedTestDispatcher()
    private val repository = FakeCarRepository()
    private val snackbars = SnackbarController(TestScope(dispatcher))

    private val car = Car(
        id = 1, plate = "34 ABC 123", name = "Fiat Egea 2021",
        insuranceEndDate = LocalDate(2027, 3, 14), kaskoEndDate = null,
        nextInspectionDate = LocalDate(2027, 8, 20), inspectionInterval = InspectionInterval.TWO_YEARS,
        oilChangeIntervalKm = 10_000, oilChangeTimeLimitMonths = 12, lastOilChangeKm = 84_000,
        lastOilChangeDate = LocalDate(2026, 9, 1), isMtvEnabled = true,
    )

    @BeforeTest
    fun setUp() = Dispatchers.setMain(dispatcher)

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    private fun viewModel() = KmUpdateViewModel(1, repository, snackbars, FixedClock.at(PROTOTYPE_TODAY), TEST_TIME_ZONE)

    private fun kms() = repository.kmEntries.value.sortedByDescending { it.date }.map { it.date to it.km }

    @Test
    fun showsTheLastEntryForTheHelperText() {
        repository.put(car, KmEntry(id = 1, carId = 1, km = 93_400, date = LocalDate(2026, 12, 18)))
        val state = viewModel().state.value

        assertThat(state.currentKm).isEqualTo(93_400)
        assertThat(state.lastEntry?.date).isEqualTo(LocalDate(2026, 12, 18))
    }

    @Test
    fun aLowerKmIsRejectedAndNothingIsSaved() {
        repository.put(car, KmEntry(id = 1, carId = 1, km = 93_400, date = LocalDate(2026, 12, 18)))
        val vm = viewModel()
        vm.km.setTextAndPlaceCursorAtEnd("92000")

        vm.onAction(KmUpdateAction.OnSaveClick)

        assertThat(vm.state.value.error).isEqualTo(KmUpdateError.BelowLastEntry(93_400))
        assertThat(kms()).containsExactly(LocalDate(2026, 12, 18) to 93_400)
    }

    @Test
    fun anEmptyFieldIsRejected() {
        repository.put(car, KmEntry(id = 1, carId = 1, km = 93_400, date = LocalDate(2026, 12, 18)))
        val vm = viewModel()

        vm.onAction(KmUpdateAction.OnSaveClick)

        assertThat(vm.state.value.error).isEqualTo(KmUpdateError.Missing)
    }

    @Test
    fun savingAddsTodaysEntryClosesAndOffersUndo() = runTest {
        repository.put(car, KmEntry(id = 1, carId = 1, km = 93_400, date = LocalDate(2026, 12, 18)))
        val vm = viewModel()
        vm.km.setTextAndPlaceCursorAtEnd("93900")

        snackbars.messages.test {
            vm.events.test {
                vm.onAction(KmUpdateAction.OnSaveClick)
                assertThat(awaitItem()).isEqualTo(KmUpdateEvent.Saved)
            }
            assertThat(kms()).containsExactly(PROTOTYPE_TODAY to 93_900, LocalDate(2026, 12, 18) to 93_400)
            snackbars.undo(awaitItem())
        }
        assertThat(kms()).containsExactly(LocalDate(2026, 12, 18) to 93_400)
    }

    @Test
    fun aSecondSaveTheSameDayOverwritesTodaysEntry() {
        repository.put(car, KmEntry(id = 1, carId = 1, km = 93_400, date = PROTOTYPE_TODAY))
        val vm = viewModel()
        vm.km.setTextAndPlaceCursorAtEnd("93500")

        vm.onAction(KmUpdateAction.OnSaveClick)

        assertThat(kms()).containsExactly(PROTOTYPE_TODAY to 93_500)
    }

    @Test
    fun aStorageErrorKeepsTheSheetOpen() = runTest {
        repository.put(car, KmEntry(id = 1, carId = 1, km = 93_400, date = LocalDate(2026, 12, 18)))
        repository.error = DataError.Local.DISK_FULL
        val vm = viewModel()
        vm.km.setTextAndPlaceCursorAtEnd("94000")

        vm.events.test {
            vm.onAction(KmUpdateAction.OnSaveClick)
            expectNoEvents()
        }
        assertThat(vm.state.value.isSaving).isFalse()
        assertThat(vm.state.value.error).isNull()
    }
}
