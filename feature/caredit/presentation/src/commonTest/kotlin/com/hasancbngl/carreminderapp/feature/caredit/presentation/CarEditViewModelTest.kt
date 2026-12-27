package com.hasancbngl.carreminderapp.feature.caredit.presentation

import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.runtime.snapshots.Snapshot
import androidx.lifecycle.SavedStateHandle
import app.cash.turbine.test
import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import assertk.assertions.isFalse
import assertk.assertions.isNotNull
import assertk.assertions.isNull
import assertk.assertions.isTrue
import com.hasancbngl.carreminderapp.core.domain.car.Car
import com.hasancbngl.carreminderapp.core.domain.car.InspectionInterval
import com.hasancbngl.carreminderapp.core.domain.history.HistoryRecord
import com.hasancbngl.carreminderapp.core.domain.history.HistoryType
import com.hasancbngl.carreminderapp.core.domain.km.KmEntry
import com.hasancbngl.carreminderapp.core.domain.util.DataError
import com.hasancbngl.carreminderapp.core.presentation.snackbar.SnackbarController
import com.hasancbngl.carreminderapp.core.testing.FakeCarRepository
import com.hasancbngl.carreminderapp.core.testing.FixedClock
import com.hasancbngl.carreminderapp.core.testing.PROTOTYPE_TODAY
import com.hasancbngl.carreminderapp.core.testing.TEST_TIME_ZONE
import com.hasancbngl.carreminderapp.feature.caredit.domain.CarFormError
import com.hasancbngl.carreminderapp.feature.caredit.domain.CarFormField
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

class CarEditViewModelTest {

    private val dispatcher = UnconfinedTestDispatcher()
    private val repository = FakeCarRepository()
    private val snackbars = SnackbarController(TestScope(dispatcher))

    private val storedCar = Car(
        id = 7,
        plate = "34 ABC 123",
        name = "Fiat Egea 2021",
        insuranceEndDate = LocalDate(2027, 3, 14),
        kaskoEndDate = LocalDate(2027, 5, 2),
        nextInspectionDate = LocalDate(2027, 8, 20),
        inspectionInterval = InspectionInterval.ONE_YEAR,
        oilChangeIntervalKm = 15_000,
        oilChangeTimeLimitMonths = null,
        lastOilChangeKm = 84_000,
        lastOilChangeDate = LocalDate(2026, 9, 1),
        isMtvEnabled = true,
        mtvNextDueDate = LocalDate(2027, 1, 31),
    )

    @BeforeTest
    fun setUp() = Dispatchers.setMain(dispatcher)

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    private fun viewModel(carId: Long = CarEditViewModel.NEW_CAR_ID) = CarEditViewModel(
        SavedStateHandle(mapOf(CarEditViewModel.CAR_ID_KEY to carId)),
        repository,
        snackbars,
        FixedClock.at(PROTOTYPE_TODAY),
        TEST_TIME_ZONE,
    )

    private fun CarEditViewModel.fillValidForm() {
        plate.setTextAndPlaceCursorAtEnd("34abc123")
        name.setTextAndPlaceCursorAtEnd("  Fiat Egea 2021 ")
        lastOilChangeKm.setTextAndPlaceCursorAtEnd("84000")
        currentKm.setTextAndPlaceCursorAtEnd("89400")
        onAction(CarEditAction.OnInsuranceEndChange(LocalDate(2027, 3, 14)))
        onAction(CarEditAction.OnInspectionNextChange(LocalDate(2027, 8, 20)))
        Snapshot.sendApplyNotifications()
    }

    @Test
    fun aNewFormStartsWithTheDesignedDefaults() {
        val vm = viewModel()
        val state = vm.state.value

        assertThat(vm.oilIntervalKm.text.toString()).isEqualTo("10000")
        assertThat(vm.oilMonths.text.toString()).isEqualTo("12")
        assertThat(state.lastOilChangeDate).isEqualTo(PROTOTYPE_TODAY)
        assertThat(state.inspectionInterval).isEqualTo(InspectionInterval.TWO_YEARS)
        assertThat(state.isMtvEnabled).isTrue()
        assertThat(state.hasKasko).isFalse()
        assertThat(state.nextMtvDate).isEqualTo(LocalDate(2027, 1, 31))
        assertThat(state.errors).isEmpty()
    }

    @Test
    fun noErrorsShowBeforeSaveIsTappedEvenWhileTyping() {
        val vm = viewModel()
        vm.plate.setTextAndPlaceCursorAtEnd("x")
        Snapshot.sendApplyNotifications()

        assertThat(vm.state.value.errors).isEmpty()
    }

    @Test
    fun savingAnEmptyFormShowsTheErrorsAndAddsNothing() = runTest {
        val vm = viewModel()

        vm.events.test {
            vm.onAction(CarEditAction.OnSaveClick)
            assertThat(awaitItem()).isEqualTo(CarEditEvent.ShowErrors)
        }
        assertThat(vm.state.value.errors.keys.toList()).containsExactly(
            CarFormField.PLATE, CarFormField.NAME, CarFormField.INSURANCE_END,
            CarFormField.INSPECTION_NEXT, CarFormField.OIL_LAST_KM, CarFormField.CURRENT_KM,
        )
        assertThat(repository.cars.value).isEmpty()
    }

    @Test
    fun afterSaveErrorsUpdateWhileTyping() {
        val vm = viewModel()
        vm.onAction(CarEditAction.OnSaveClick)

        vm.name.setTextAndPlaceCursorAtEnd("Clio")
        Snapshot.sendApplyNotifications()
        vm.onAction(CarEditAction.OnKaskoToggle(true))

        val errors = vm.state.value.errors
        assertThat(errors[CarFormField.NAME]).isNull()
        assertThat(errors[CarFormField.KASKO_END]).isEqualTo(CarFormError.KaskoMissing)
    }

    @Test
    fun savingAValidFormAddsTheNormalizedCarAndClosesWithASnackbar() = runTest {
        val vm = viewModel()
        vm.fillValidForm()

        snackbars.messages.test {
            vm.events.test {
                vm.onAction(CarEditAction.OnSaveClick)
                assertThat(awaitItem()).isEqualTo(CarEditEvent.Saved)
            }
            assertThat(awaitItem().undo).isNull()
        }
        val car = repository.cars.value.single()
        assertThat(car.plate).isEqualTo("34 ABC 123")
        assertThat(car.name).isEqualTo("Fiat Egea 2021")
        assertThat(car.oilChangeTimeLimitMonths).isEqualTo(12)
        assertThat(repository.kmEntries.value.map { it.km }).containsExactly(89_400)
        assertThat(vm.plate.text.toString()).isEqualTo("34 ABC 123")
    }

    @Test
    fun anEmptyTimeLimitIsSavedAsNoTimeLimit() = runTest {
        val vm = viewModel()
        vm.fillValidForm()
        vm.oilMonths.setTextAndPlaceCursorAtEnd("")

        vm.events.test {
            vm.onAction(CarEditAction.OnSaveClick)
            assertThat(awaitItem()).isEqualTo(CarEditEvent.Saved)
        }
        assertThat(repository.cars.value.single().oilChangeTimeLimitMonths).isNull()
    }

    @Test
    fun aPlateAlreadyUsedByAnotherCarIsAFieldError() = runTest {
        repository.put(storedCar.copy(id = 1), KmEntry(carId = 1, km = 1, date = PROTOTYPE_TODAY))
        val vm = viewModel()
        vm.fillValidForm()

        vm.events.test {
            vm.onAction(CarEditAction.OnSaveClick)
            assertThat(awaitItem()).isEqualTo(CarEditEvent.ShowErrors)
        }
        assertThat(vm.state.value.errors[CarFormField.PLATE]).isEqualTo(CarFormError.PlateTaken)
    }

    @Test
    fun aStorageErrorKeepsTheFormOpenAndShowsASnackbar() = runTest {
        repository.error = DataError.Local.DISK_FULL
        val vm = viewModel()
        vm.fillValidForm()

        snackbars.messages.test {
            vm.events.test {
                vm.onAction(CarEditAction.OnSaveClick)
                expectNoEvents()
            }
            awaitItem()
        }
        assertThat(vm.state.value.isSaving).isFalse()
    }

    @Test
    fun editingPrefillsTheFormFromTheStoredCar() = runTest {
        repository.put(storedCar, KmEntry(carId = 7, km = 91_000, date = LocalDate(2026, 12, 1)))
        val vm = viewModel(carId = 7)
        val state = vm.state.value

        assertThat(state.isEditing).isTrue()
        assertThat(state.isLoading).isFalse()
        assertThat(vm.plate.text.toString()).isEqualTo("34 ABC 123")
        assertThat(vm.oilIntervalKm.text.toString()).isEqualTo("15000")
        assertThat(vm.oilMonths.text.toString()).isEqualTo("")
        assertThat(vm.currentKm.text.toString()).isEqualTo("91000")
        assertThat(state.hasKasko).isTrue()
        assertThat(state.inspectionInterval).isEqualTo(InspectionInterval.ONE_YEAR)
    }

    @Test
    fun editingCannotLowerTheKmBelowTheLastEntry() = runTest {
        repository.put(storedCar, KmEntry(carId = 7, km = 91_000, date = LocalDate(2026, 12, 1)))
        val vm = viewModel(carId = 7)
        vm.currentKm.setTextAndPlaceCursorAtEnd("90999")

        vm.onAction(CarEditAction.OnSaveClick)

        assertThat(vm.state.value.errors[CarFormField.CURRENT_KM]).isEqualTo(CarFormError.CurrentKmBelowLastEntry(91_000))
    }

    @Test
    fun savingAnEditOffersAnUndoThatRestoresTheCar() = runTest {
        repository.put(storedCar, KmEntry(carId = 7, km = 91_000, date = LocalDate(2026, 12, 1)))
        val vm = viewModel(carId = 7)
        vm.name.setTextAndPlaceCursorAtEnd("Renamed")

        snackbars.messages.test {
            vm.onAction(CarEditAction.OnSaveClick)
            val message = awaitItem()
            assertThat(repository.cars.value.single().name).isEqualTo("Renamed")

            snackbars.undo(message)
        }
        assertThat(repository.cars.value.single()).isEqualTo(storedCar)
    }

    @Test
    fun aMissingCarClosesTheForm() = runTest {
        val vm = viewModel(carId = 42)

        vm.events.test { assertThat(awaitItem()).isEqualTo(CarEditEvent.NotFound) }
    }

    @Test
    fun deleteAsksFirstWithTheHistoryCountThenDeletes() = runTest {
        repository.put(storedCar, KmEntry(carId = 7, km = 91_000, date = LocalDate(2026, 12, 1)))
        repository.history.value = listOf(
            HistoryRecord(id = 1, carId = 7, type = HistoryType.INSURANCE, date = PROTOTYPE_TODAY, km = null, note = null),
            HistoryRecord(id = 2, carId = 8, type = HistoryType.INSURANCE, date = PROTOTYPE_TODAY, km = null, note = null),
        )
        val vm = viewModel(carId = 7)

        vm.onAction(CarEditAction.OnDeleteClick)
        assertThat(vm.state.value.deleteDialog).isEqualTo(DeleteDialogUi("34 ABC 123", "Fiat Egea 2021", 1))
        assertThat(repository.cars.value).isNotNull()

        vm.events.test {
            vm.onAction(CarEditAction.OnDeleteConfirm)
            assertThat(awaitItem()).isEqualTo(CarEditEvent.Deleted)
        }
        assertThat(repository.cars.value).isEmpty()
        assertThat(vm.state.value.deleteDialog).isNull()
    }

    @Test
    fun dismissingTheDeleteDialogKeepsTheCar() = runTest {
        repository.put(storedCar)
        val vm = viewModel(carId = 7)

        vm.onAction(CarEditAction.OnDeleteClick)
        vm.onAction(CarEditAction.OnDeleteDismiss)

        assertThat(vm.state.value.deleteDialog).isNull()
        assertThat(repository.cars.value.single()).isEqualTo(storedCar)
    }
}
