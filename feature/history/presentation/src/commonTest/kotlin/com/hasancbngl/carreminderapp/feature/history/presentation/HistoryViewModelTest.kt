package com.hasancbngl.carreminderapp.feature.history.presentation

import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.lifecycle.SavedStateHandle
import app.cash.turbine.test
import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import assertk.assertions.isFalse
import assertk.assertions.isNull
import assertk.assertions.isTrue
import com.hasancbngl.carreminderapp.core.domain.car.Car
import com.hasancbngl.carreminderapp.core.domain.car.InspectionInterval
import com.hasancbngl.carreminderapp.core.domain.history.HistoryRecord
import com.hasancbngl.carreminderapp.core.domain.history.HistoryType
import com.hasancbngl.carreminderapp.core.presentation.snackbar.SnackbarController
import com.hasancbngl.carreminderapp.core.testing.FakeCarRepository
import com.hasancbngl.carreminderapp.core.testing.FixedClock
import com.hasancbngl.carreminderapp.core.testing.PROTOTYPE_TODAY
import com.hasancbngl.carreminderapp.core.testing.TEST_TIME_ZONE
import com.hasancbngl.carreminderapp.feature.history.domain.HistoryFilter
import com.hasancbngl.carreminderapp.feature.history.domain.RecordEditError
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

class HistoryViewModelTest {

    private val dispatcher = UnconfinedTestDispatcher()
    private val repository = FakeCarRepository()
    private val snackbars = SnackbarController(TestScope(dispatcher))

    private val car = Car(
        id = 1, plate = "06 KLM 482", name = "Renault Clio 2019",
        insuranceEndDate = LocalDate(2027, 6, 10), kaskoEndDate = null,
        nextInspectionDate = LocalDate(2026, 12, 16), inspectionInterval = InspectionInterval.TWO_YEARS,
        oilChangeIntervalKm = 15_000, oilChangeTimeLimitMonths = null,
        lastOilChangeKm = 60_000, lastOilChangeDate = LocalDate(2026, 6, 1), isMtvEnabled = true,
        mtvNextDueDate = LocalDate(2027, 1, 31),
    )
    private val oil = HistoryRecord(id = 10, carId = 1, type = HistoryType.OIL_CHANGE, date = LocalDate(2026, 6, 1), km = 60_000, note = "Castrol · 2,100 TL")
    private val mtv = HistoryRecord(id = 11, carId = 1, type = HistoryType.MTV_JULY, date = LocalDate(2026, 7, 28), km = null, note = null)

    @BeforeTest
    fun setUp() = Dispatchers.setMain(dispatcher)

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    private fun viewModel(carId: Long = 1) = HistoryViewModel(
        SavedStateHandle(mapOf(HistoryViewModel.CAR_ID_KEY to carId)),
        repository, snackbars, FixedClock.at(PROTOTYPE_TODAY), TEST_TIME_ZONE,
    )

    @Test
    fun aCarWithoutRecordsShowsNoHistoryAndDisablesKaskoWithoutKasko() {
        repository.put(car)
        val state = viewModel().state.value

        assertThat(state.hasRecords).isFalse()
        assertThat(state.isKaskoFilterEnabled).isFalse()
        assertThat(state.months).isEmpty()
    }

    @Test
    fun aKaskoRecordEnablesTheKaskoFilterEvenWithoutKaskoNow() {
        repository.put(car)
        repository.history.value = listOf(oil.copy(id = 12, type = HistoryType.KASKO))

        assertThat(viewModel().state.value.isKaskoFilterEnabled).isTrue()
    }

    @Test
    fun filteringNarrowsTheMonthsAndAFilterWithoutMatchesKeepsHasRecords() {
        repository.put(car)
        repository.history.value = listOf(oil, mtv)
        val vm = viewModel()

        assertThat(vm.state.value.months.flatMap { it.records }.map { it.id }).containsExactly(11L, 10L)
        vm.onAction(HistoryAction.OnFilterClick(HistoryFilter.MTV))
        assertThat(vm.state.value.months.flatMap { it.records }.map { it.id }).containsExactly(11L)
        vm.onAction(HistoryAction.OnFilterClick(HistoryFilter.INSURANCE))
        assertThat(vm.state.value.months).isEmpty()
        assertThat(vm.state.value.hasRecords).isTrue()
    }

    @Test
    fun editingPrefillsTheSheetAndSavingUpdatesTheRecordWithUndo() = runTest {
        repository.put(car)
        repository.history.value = listOf(oil)
        val vm = viewModel()
        vm.onAction(HistoryAction.OnRecordClick(oil))
        assertThat(vm.editKm.text.toString()).isEqualTo("60000")
        assertThat(vm.editNote.text.toString()).isEqualTo("Castrol · 2,100 TL")

        vm.editNote.setTextAndPlaceCursorAtEnd("  Shell  ")
        vm.onAction(HistoryAction.OnEditDateChange(LocalDate(2026, 6, 2)))
        snackbars.messages.test {
            vm.onAction(HistoryAction.OnEditSave)
            val message = awaitItem()
            assertThat(repository.history.value.single()).isEqualTo(oil.copy(date = LocalDate(2026, 6, 2), note = "Shell"))
            assertThat(vm.state.value.editSheet).isNull()
            snackbars.undo(message)
        }
        assertThat(repository.history.value.single()).isEqualTo(oil)
    }

    @Test
    fun anOilRecordWithoutKmOrAFutureDateIsNotSaved() {
        repository.put(car)
        repository.history.value = listOf(oil)
        val vm = viewModel()
        vm.onAction(HistoryAction.OnRecordClick(oil))
        vm.editKm.setTextAndPlaceCursorAtEnd("")
        vm.onAction(HistoryAction.OnEditDateChange(LocalDate(2026, 12, 22)))

        vm.onAction(HistoryAction.OnEditSave)

        val errors = vm.state.value.editSheet?.errors
        assertThat(errors?.km).isEqualTo(RecordEditError.OilKmMissing)
        assertThat(errors?.date).isEqualTo(RecordEditError.DateInFuture)
        assertThat(repository.history.value.single()).isEqualTo(oil)
    }

    @Test
    fun clearingTheKmOfANonOilRecordSavesItWithoutKm() {
        repository.put(car)
        val withKm = mtv.copy(km = 70_000)
        repository.history.value = listOf(withKm)
        val vm = viewModel()
        vm.onAction(HistoryAction.OnRecordClick(withKm))
        vm.editKm.setTextAndPlaceCursorAtEnd("")

        vm.onAction(HistoryAction.OnEditSave)

        assertThat(repository.history.value.single().km).isNull()
    }

    @Test
    fun deletingARecordOffersUndoAndDoesNotTouchTheCar() = runTest {
        repository.put(car)
        repository.history.value = listOf(oil, mtv)
        val vm = viewModel()
        vm.onAction(HistoryAction.OnRecordClick(mtv))

        snackbars.messages.test {
            vm.onAction(HistoryAction.OnEditDelete)
            val message = awaitItem()
            assertThat(repository.history.value).containsExactly(oil)
            assertThat(repository.cars.value.single()).isEqualTo(car)
            snackbars.undo(message)
        }
        assertThat(repository.history.value.map { it.id }.toSet()).isEqualTo(setOf(10L, 11L))
    }

    @Test
    fun aMissingCarClosesTheScreen() = runTest {
        viewModel(carId = 42).events.test { assertThat(awaitItem()).isEqualTo(HistoryEvent.NotFound) }
    }
}
