package com.hasancbngl.carreminderapp.feature.carlist.presentation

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
import com.hasancbngl.carreminderapp.core.domain.km.KmEntry
import com.hasancbngl.carreminderapp.core.domain.tracking.TrackedItemType
import com.hasancbngl.carreminderapp.core.testing.FakeCarRepository
import com.hasancbngl.carreminderapp.core.testing.FixedClock
import com.hasancbngl.carreminderapp.core.testing.PROTOTYPE_TODAY
import com.hasancbngl.carreminderapp.core.testing.TEST_TIME_ZONE
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test

private fun car(id: Long, plate: String, insurance: LocalDate, inspection: LocalDate = LocalDate(2028, 5, 10)) = Car(
    id = id,
    plate = plate,
    name = "Car $id",
    insuranceEndDate = insurance,
    kaskoEndDate = null,
    nextInspectionDate = inspection,
    inspectionInterval = InspectionInterval.TWO_YEARS,
    oilChangeIntervalKm = 15_000,
    oilChangeTimeLimitMonths = null,
    lastOilChangeKm = 20_000,
    lastOilChangeDate = LocalDate(2026, 10, 10),
    isMtvEnabled = false,
)

private fun km(km: Int, date: LocalDate) = KmEntry(carId = 0, km = km, date = date)

class CarListViewModelTest {

    private val repository = FakeCarRepository()

    @BeforeTest
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    private fun viewModel(today: LocalDate = PROTOTYPE_TODAY) =
        CarListViewModel(repository, FixedClock.at(today), TEST_TIME_ZONE)

    @Test
    fun isLoadingUntilTheCarsArriveThenShowsTheEmptyList() = runTest {
        val vm = viewModel()
        assertThat(vm.state.value.isLoading).isTrue()

        vm.state.test {
            val loaded = expectMostRecentItem()
            assertThat(loaded.isLoading).isFalse()
            assertThat(loaded.cars).isEmpty()
        }
    }

    @Test
    fun carsAreSortedOverdueFirstThenByDaysLeftWithTheirMostUrgentItem() = runTest {
        repository.put(car(1, "OK", insurance = LocalDate(2027, 6, 10)), km(24_000, PROTOTYPE_TODAY))
        repository.put(car(2, "OVERDUE", insurance = LocalDate(2026, 12, 10)), km(24_000, PROTOTYPE_TODAY))
        repository.put(car(3, "SOON", insurance = LocalDate(2026, 12, 30)), km(24_000, PROTOTYPE_TODAY))

        viewModel().state.test {
            val cars = expectMostRecentItem().cars
            assertThat(cars.map { it.plate }).containsExactly("OVERDUE", "SOON", "OK")
            assertThat(cars.first().urgentItem.type).isEqualTo(TrackedItemType.INSURANCE)
            assertThat(cars.first().urgentItem.daysLeft).isEqualTo(-11)
        }
    }

    @Test
    fun carsWithEqualUrgencyKeepTheOrderTheyWereAdded() = runTest {
        repository.put(car(5, "FIRST", insurance = LocalDate(2027, 6, 10)), km(24_000, PROTOTYPE_TODAY))
        repository.put(car(4, "SECOND", insurance = LocalDate(2027, 6, 10)), km(24_000, PROTOTYPE_TODAY))

        viewModel().state.test {
            assertThat(expectMostRecentItem().cars.map { it.plate }).containsExactly("FIRST", "SECOND")
        }
    }

    @Test
    fun summaryCountsItemsAcrossAllCarsNotCars() = runTest {
        // One car with two overdue items, one with one due-soon item.
        repository.put(car(1, "A", insurance = LocalDate(2026, 12, 1), inspection = LocalDate(2026, 12, 2)), km(24_000, PROTOTYPE_TODAY))
        repository.put(car(2, "B", insurance = LocalDate(2027, 1, 1)), km(24_000, PROTOTYPE_TODAY))

        viewModel().state.test {
            val state = expectMostRecentItem()
            assertThat(state.overdueCount).isEqualTo(2)
            assertThat(state.dueSoonCount).isEqualTo(1)
        }
    }

    @Test
    fun theStaleNudgeAppearsOnlyAfter14DaysWithoutAKmEntry() = runTest {
        repository.put(car(1, "FRESH", insurance = LocalDate(2027, 6, 10)), km(24_000, LocalDate(2026, 12, 7)))
        repository.put(car(2, "STALE", insurance = LocalDate(2027, 6, 10)), km(24_000, LocalDate(2026, 12, 6)))

        viewModel().state.test {
            val cars = expectMostRecentItem().cars.associateBy { it.plate }
            assertThat(cars.getValue("FRESH").staleKmDate).isNull()
            assertThat(cars.getValue("STALE").staleKmDate).isEqualTo(LocalDate(2026, 12, 6))
        }
    }

    @Test
    fun todayFollowsTheClockInTheInjectedTimeZone() = runTest {
        // 23:30 in Istanbul on the 21st is still the 21st there.
        val vm = CarListViewModel(repository, FixedClock.at(PROTOTYPE_TODAY, LocalTime(23, 30)), TEST_TIME_ZONE)

        vm.state.test { assertThat(expectMostRecentItem().today).isEqualTo(PROTOTYPE_TODAY) }
    }

    @Test
    fun aDeletedCarDisappearsFromTheList() = runTest {
        repository.put(car(1, "A", insurance = LocalDate(2027, 6, 10)), km(24_000, PROTOTYPE_TODAY))

        viewModel().state.test {
            assertThat(expectMostRecentItem().cars.map { it.id }).containsExactly(1L)
            repository.deleteCar(1)
            assertThat(awaitItem().cars).isEmpty()
        }
    }
}
