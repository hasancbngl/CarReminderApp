package com.hasancbngl.carreminderapp.core.data.car

import app.cash.turbine.test
import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.hasSize
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import assertk.assertions.isFalse
import assertk.assertions.isNull
import assertk.assertions.isTrue
import com.hasancbngl.carreminderapp.core.domain.car.CarWithKm
import com.hasancbngl.carreminderapp.core.domain.km.KmEntry
import com.hasancbngl.carreminderapp.core.domain.util.DataError
import com.hasancbngl.carreminderapp.core.domain.util.Result
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate
import kotlin.test.Test

class LocalCarRepositoryTest {

    private val cars = FakeCarLocalDataSource()
    private val km = FakeKmEntryLocalDataSource()
    private val transactor = FakeDatabaseTransactor()
    private val repository = LocalCarRepository(cars, km, transactor)

    private val today = LocalDate(2026, 12, 26)

    @Test
    fun `no cars gives an empty list`() = runTest {
        assertThat(repository.observeCars().first()).isEmpty()
    }

    @Test
    fun `each car gets its own latest km entry and a car without entries gets null`() = runTest {
        val a = testCar(id = 1, plate = "A")
        val b = testCar(id = 2, plate = "B")
        cars.cars.value = listOf(a, b)
        val aOld = KmEntry(id = 1, carId = 1, km = 100, date = LocalDate(2026, 1, 1))
        val aNew = KmEntry(id = 2, carId = 1, km = 200, date = LocalDate(2026, 2, 1))
        val deletedCarEntry = KmEntry(id = 3, carId = 99, km = 999_999, date = LocalDate(2026, 3, 1))
        km.entries.value = listOf(aOld, aNew, deletedCarEntry)

        assertThat(repository.observeCars().first()).containsExactly(
            CarWithKm(a, aNew),
            CarWithKm(b, null),
        )
    }

    @Test
    fun `cars keep the order of the data source`() = runTest {
        cars.cars.value = listOf(testCar(id = 9, plate = "Z"), testCar(id = 1, plate = "A"))

        assertThat(repository.observeCars().first().map { it.car.id }).containsExactly(9L, 1L)
    }

    @Test
    fun `a new km entry updates the observed car list`() = runTest {
        cars.cars.value = listOf(testCar(id = 1))

        repository.observeCars().test {
            assertThat(awaitItem().single().latestKmEntry).isNull()
            km.insertEntry(KmEntry(carId = 1, km = 89_400, date = today))
            assertThat(awaitItem().single().latestKmEntry?.km).isEqualTo(89_400)
        }
    }

    @Test
    fun `a km entry of another car does not re-emit the same car list`() = runTest {
        cars.cars.value = listOf(testCar(id = 1))

        repository.observeCars().test {
            awaitItem()
            km.insertEntry(KmEntry(carId = 99, km = 1, date = today))
            expectNoEvents()
        }
    }

    @Test
    fun `single car is null when it does not exist even if km entries remain`() = runTest {
        km.entries.value = listOf(KmEntry(id = 1, carId = 5, km = 10, date = today))

        assertThat(repository.observeCar(5).first()).isNull()
    }

    @Test
    fun `single car comes with its latest km entry`() = runTest {
        val car = testCar(id = 5)
        cars.cars.value = listOf(car)
        val entry = KmEntry(id = 1, carId = 5, km = 10, date = today)
        km.entries.value = listOf(entry)

        assertThat(repository.observeCar(5).first()).isEqualTo(CarWithKm(car, entry))
    }

    @Test
    fun `adding a car returns the car id and writes the first km entry in one transaction`() = runTest {
        cars.nextId = 7
        km.nextId = 500 // different from the car id, so returning the wrong id is caught

        val result = repository.addCar(testCar(), currentKm = 89_400, today = today)

        assertThat(result).isEqualTo(Result.Success(7L))
        assertThat(km.entries.value).containsExactly(KmEntry(id = 500, carId = 7, km = 89_400, date = today))
        assertThat(transactor.results).hasSize(1)
        assertThat(transactor.rolledBack).isFalse()
    }

    @Test
    fun `failed car insert writes no km entry and returns the error`() = runTest {
        cars.insertError = DataError.Local.DISK_FULL

        val result = repository.addCar(testCar(), currentKm = 89_400, today = today)

        assertThat(result).isEqualTo(Result.Error(DataError.Local.DISK_FULL))
        assertThat(km.entries.value).isEmpty()
        assertThat(transactor.rolledBack).isTrue()
    }

    @Test
    fun `failed km insert returns the error so the transaction rolls the car back`() = runTest {
        km.insertError = DataError.Local.UNKNOWN

        val result = repository.addCar(testCar(), currentKm = 89_400, today = today)

        assertThat(result).isEqualTo(Result.Error(DataError.Local.UNKNOWN))
        assertThat(transactor.rolledBack).isTrue()
    }

    @Test
    fun `adding a car stores the normalized plate`() = runTest {
        repository.addCar(testCar(plate = "  35 izm482 "), currentKm = 1, today = today)

        assertThat(cars.cars.value.single().plate).isEqualTo("35 İZM 482")
    }

    @Test
    fun `updating a car stores the normalized plate and keeps other fields`() = runTest {
        cars.cars.value = listOf(testCar(id = 1))
        val edited = testCar(id = 1, plate = "06klm482").copy(name = "Renault Clio")

        repository.updateCar(edited)

        assertThat(cars.cars.value.single()).isEqualTo(edited.copy(plate = "06 KLM 482"))
    }

    @Test
    fun `duplicate plate on add is returned and no km entry is written`() = runTest {
        cars.insertError = DataError.Local.ALREADY_EXISTS

        val result = repository.addCar(testCar(), currentKm = 1, today = today)

        assertThat(result).isEqualTo(Result.Error(DataError.Local.ALREADY_EXISTS))
        assertThat(km.entries.value).isEmpty()
    }

    @Test
    fun `update and delete pass every error through`() = runTest {
        DataError.Local.entries.forEach { error ->
            cars.updateError = error
            cars.deleteError = error
            assertThat(repository.updateCar(testCar(id = 1)), name = "update $error").isEqualTo(Result.Error(error))
            assertThat(repository.deleteCar(1), name = "delete $error").isEqualTo(Result.Error(error))
        }
    }

    @Test
    fun `update and delete change the stored car`() = runTest {
        cars.cars.value = listOf(testCar(id = 1), testCar(id = 2))

        assertThat(repository.updateCar(testCar(id = 1, plate = "NEW"))).isEqualTo(Result.Success(Unit))
        assertThat(repository.deleteCar(2)).isEqualTo(Result.Success(Unit))
        assertThat(cars.cars.value.map { it.plate }).containsExactly("NEW")
    }
}
