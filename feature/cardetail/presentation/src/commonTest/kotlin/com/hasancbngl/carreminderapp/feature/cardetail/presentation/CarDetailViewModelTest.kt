package com.hasancbngl.carreminderapp.feature.cardetail.presentation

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
import com.hasancbngl.carreminderapp.core.domain.history.HistoryType
import com.hasancbngl.carreminderapp.core.domain.km.KmEntry
import com.hasancbngl.carreminderapp.core.domain.tracking.TrackedItemType
import com.hasancbngl.carreminderapp.core.presentation.snackbar.SnackbarController
import com.hasancbngl.carreminderapp.core.testing.FakeCarRepository
import com.hasancbngl.carreminderapp.core.testing.FixedClock
import com.hasancbngl.carreminderapp.core.testing.PROTOTYPE_TODAY
import com.hasancbngl.carreminderapp.core.testing.TEST_TIME_ZONE
import com.hasancbngl.carreminderapp.feature.cardetail.domain.MarkDoneError
import com.hasancbngl.carreminderapp.feature.cardetail.domain.NextDue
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

class CarDetailViewModelTest {

    private val dispatcher = UnconfinedTestDispatcher()
    private val repository = FakeCarRepository()
    private val snackbars = SnackbarController(TestScope(dispatcher))

    private val fiat = Car(
        id = 1,
        plate = "34 ABC 123",
        name = "Fiat Egea 2021",
        insuranceEndDate = LocalDate(2027, 3, 14),
        kaskoEndDate = LocalDate(2027, 5, 2),
        nextInspectionDate = LocalDate(2027, 8, 20),
        inspectionInterval = InspectionInterval.TWO_YEARS,
        oilChangeIntervalKm = 10_000,
        oilChangeTimeLimitMonths = 12,
        lastOilChangeKm = 84_000,
        lastOilChangeDate = LocalDate(2026, 9, 1),
        isMtvEnabled = true,
        mtvNextDueDate = LocalDate(2027, 1, 31),
    )
    private val entries = arrayOf(
        KmEntry(id = 1, carId = 1, km = 84_000, date = LocalDate(2026, 9, 1)),
        KmEntry(id = 2, carId = 1, km = 91_900, date = LocalDate(2026, 11, 21)),
        KmEntry(id = 3, carId = 1, km = 93_400, date = LocalDate(2026, 12, 18)),
    )

    @BeforeTest
    fun setUp() = Dispatchers.setMain(dispatcher)

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    private fun viewModel(markDone: String? = null, carId: Long = 1) = CarDetailViewModel(
        SavedStateHandle(mapOf(CarDetailViewModel.CAR_ID_KEY to carId, CarDetailViewModel.MARK_DONE_KEY to markDone)),
        repository,
        snackbars,
        FixedClock.at(PROTOTYPE_TODAY),
        TEST_TIME_ZONE,
    )

    @Test
    fun showsTheCarWithOilSeparateAndTheRestSortedByUrgency() {
        repository.put(fiat, *entries)
        val state = viewModel().state.value

        assertThat(state.isLoading).isFalse()
        assertThat(state.currentKm).isEqualTo(93_400)
        assertThat(state.isKmStale).isFalse()
        assertThat(state.oil?.kmLeft).isEqualTo(600)
        assertThat(state.items.map { it.type }).containsExactly(
            TrackedItemType.MTV, TrackedItemType.INSURANCE, TrackedItemType.KASKO, TrackedItemType.VEHICLE_INSPECTION,
        )
        assertThat(state.hasKasko).isTrue()
        assertThat(state.isMtvEnabled).isTrue()
    }

    @Test
    fun hintsAppearWithoutKaskoAndWithMtvOff() {
        repository.put(fiat.copy(kaskoEndDate = null, isMtvEnabled = false, mtvNextDueDate = null), *entries)
        val state = viewModel().state.value

        assertThat(state.hasKasko).isFalse()
        assertThat(state.isMtvEnabled).isFalse()
        assertThat(state.items.map { it.type }).containsExactly(TrackedItemType.INSURANCE, TrackedItemType.VEHICLE_INSPECTION)
    }

    @Test
    fun aLastKmEntryOlderThan14DaysIsStale() {
        repository.put(fiat, KmEntry(id = 1, carId = 1, km = 90_000, date = LocalDate(2026, 12, 6)))

        assertThat(viewModel().state.value.isKmStale).isTrue()
    }

    @Test
    fun theOilSheetStartsWithTheCurrentKmAndTheOthersEmpty() {
        repository.put(fiat, *entries)
        val vm = viewModel()

        vm.onAction(CarDetailAction.OnMarkDoneClick(TrackedItemType.OIL_CHANGE))
        assertThat(vm.sheetKm.text.toString()).isEqualTo("93400")
        assertThat(vm.state.value.sheet?.doneDate).isEqualTo(PROTOTYPE_TODAY)
        assertThat(vm.state.value.sheet?.nextDue).isEqualTo(NextDue.Oil(103_400, LocalDate(2027, 12, 21)))

        vm.onAction(CarDetailAction.OnMarkDoneClick(TrackedItemType.INSURANCE))
        assertThat(vm.sheetKm.text.toString()).isEqualTo("")
        assertThat(vm.state.value.sheet?.nextDue).isEqualTo(NextDue.OnDate(LocalDate(2028, 3, 14)))
    }

    @Test
    fun thePreviewFollowsTheTypedKmAndTheDoneDate() {
        repository.put(fiat, *entries)
        val vm = viewModel()
        vm.onAction(CarDetailAction.OnMarkDoneClick(TrackedItemType.OIL_CHANGE))

        vm.sheetKm.setTextAndPlaceCursorAtEnd("94000")
        Snapshot.sendApplyNotifications()
        vm.onAction(CarDetailAction.OnDoneDateChange(LocalDate(2026, 12, 1)))

        assertThat(vm.state.value.sheet?.nextDue).isEqualTo(NextDue.Oil(104_000, LocalDate(2027, 12, 1)))
    }

    @Test
    fun aFutureDateOrMissingOilKmKeepsTheSheetOpenWithErrors() {
        repository.put(fiat, *entries)
        val vm = viewModel()
        vm.onAction(CarDetailAction.OnMarkDoneClick(TrackedItemType.OIL_CHANGE))
        vm.sheetKm.setTextAndPlaceCursorAtEnd("")
        vm.onAction(CarDetailAction.OnDoneDateChange(LocalDate(2027, 1, 15)))

        vm.onAction(CarDetailAction.OnSheetSave)

        val sheet = vm.state.value.sheet
        assertThat(sheet?.errors?.date).isEqualTo(MarkDoneError.DateInFuture)
        assertThat(sheet?.errors?.km).isEqualTo(MarkDoneError.OilKmMissing)
        assertThat(repository.history.value).isEmpty()
    }

    @Test
    fun savingRollsTheDueDateForwardSavesHistoryAndOffersUndo() = runTest {
        repository.put(fiat, *entries)
        val vm = viewModel()
        vm.onAction(CarDetailAction.OnMarkDoneClick(TrackedItemType.INSURANCE))
        vm.sheetNote.setTextAndPlaceCursorAtEnd("Allianz · 8,900 TL")

        snackbars.messages.test {
            vm.onAction(CarDetailAction.OnSheetSave)
            val message = awaitItem()

            assertThat(vm.state.value.sheet).isNull()
            assertThat(repository.cars.value.single().insuranceEndDate).isEqualTo(LocalDate(2028, 3, 14))
            val record = repository.history.value.single()
            assertThat(record.type).isEqualTo(HistoryType.INSURANCE)
            assertThat(record.note).isEqualTo("Allianz · 8,900 TL")
            assertThat(message.undo).isNotNull()

            snackbars.undo(message)
        }
        assertThat(repository.cars.value.single()).isEqualTo(fiat)
        assertThat(repository.history.value).isEmpty()
    }

    @Test
    fun markingMtvPaidSavesTheHalfThatWasDue() {
        repository.put(fiat, *entries)
        val vm = viewModel()
        vm.onAction(CarDetailAction.OnMarkDoneClick(TrackedItemType.MTV))

        vm.onAction(CarDetailAction.OnSheetSave)

        assertThat(repository.history.value.single().type).isEqualTo(HistoryType.MTV_JANUARY)
        assertThat(repository.cars.value.single().mtvNextDueDate).isEqualTo(LocalDate(2027, 7, 31))
        assertThat(vm.state.value.items.first { it.type == TrackedItemType.MTV }.daysLeft).isEqualTo(222)
    }

    @Test
    fun dismissingTheSheetSavesNothing() {
        repository.put(fiat, *entries)
        val vm = viewModel()
        vm.onAction(CarDetailAction.OnMarkDoneClick(TrackedItemType.KASKO))

        vm.onAction(CarDetailAction.OnSheetDismiss)

        assertThat(vm.state.value.sheet).isNull()
        assertThat(repository.cars.value.single()).isEqualTo(fiat)
    }

    @Test
    fun aMarkDoneArgumentOpensThatSheetOnceTheCarIsLoaded() {
        repository.put(fiat, *entries)

        val vm = viewModel(markDone = TrackedItemType.VEHICLE_INSPECTION.name)

        assertThat(vm.state.value.sheet?.item?.type).isEqualTo(TrackedItemType.VEHICLE_INSPECTION)
    }

    @Test
    fun anUnknownOrMissingItemOpensNoSheet() {
        repository.put(fiat.copy(kaskoEndDate = null), *entries)

        assertThat(viewModel(markDone = "NOPE").state.value.sheet).isNull()
        assertThat(viewModel(markDone = TrackedItemType.KASKO.name).state.value.sheet).isNull()
    }

    @Test
    fun aDeletedCarClosesTheScreen() = runTest {
        val vm = viewModel(carId = 42)

        vm.events.test { assertThat(awaitItem()).isEqualTo(CarDetailEvent.NotFound) }
    }
}

class CarDetailKmSheetTest {
    private val dispatcher = UnconfinedTestDispatcher()
    private val repository = FakeCarRepository()

    @BeforeTest
    fun setUp() = Dispatchers.setMain(dispatcher)

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    private val car = Car(
        id = 1, plate = "35 IZM 482", name = "Renault Megane 2020",
        insuranceEndDate = LocalDate(2027, 4, 20), kaskoEndDate = null,
        nextInspectionDate = LocalDate(2027, 11, 2), inspectionInterval = InspectionInterval.TWO_YEARS,
        oilChangeIntervalKm = 10_000, oilChangeTimeLimitMonths = 12, lastOilChangeKm = 70_000,
        lastOilChangeDate = LocalDate(2026, 7, 15), isMtvEnabled = false,
    )

    private fun viewModel(updateKm: Boolean = false) = CarDetailViewModel(
        SavedStateHandle(mapOf(CarDetailViewModel.CAR_ID_KEY to 1L, CarDetailViewModel.UPDATE_KM_KEY to updateKm)),
        repository, SnackbarController(TestScope(dispatcher)), FixedClock.at(PROTOTYPE_TODAY), TEST_TIME_ZONE,
    )

    @Test
    fun everyOpeningOfTheKmSheetGetsANewSessionAndDismissClosesIt() {
        repository.put(car, KmEntry(id = 1, carId = 1, km = 74_000, date = LocalDate(2026, 12, 1)))
        val vm = viewModel()

        vm.onAction(CarDetailAction.OnUpdateKmClick)
        val first = vm.state.value.kmSheetSession
        vm.onAction(CarDetailAction.OnKmSheetDismiss)
        assertThat(vm.state.value.kmSheetSession).isNull()
        vm.onAction(CarDetailAction.OnUpdateKmClick)

        assertThat(first).isNotNull()
        assertThat(vm.state.value.kmSheetSession == first).isFalse()
    }

    @Test
    fun theUpdateKmArgumentOpensTheKmSheetOnLoad() {
        repository.put(car, KmEntry(id = 1, carId = 1, km = 74_000, date = LocalDate(2026, 12, 1)))

        assertThat(viewModel(updateKm = true).state.value.kmSheetSession).isNotNull()
    }
}
