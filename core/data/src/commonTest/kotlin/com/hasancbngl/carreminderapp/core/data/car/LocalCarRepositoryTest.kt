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
import com.hasancbngl.carreminderapp.core.domain.car.CarSnapshot
import com.hasancbngl.carreminderapp.core.domain.car.CarWithKm
import com.hasancbngl.carreminderapp.core.domain.history.HistoryRecord
import com.hasancbngl.carreminderapp.core.domain.history.HistoryType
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
    private val history = FakeHistoryRecordLocalDataSource()
    private val transactor = FakeDatabaseTransactor()
    private val repository = LocalCarRepository(cars, km, history, transactor)

    private val today = LocalDate(2026, 12, 26)

    private fun kmOf(carId: Long) = km.entries.value.filter { it.carId == carId }
        .sortedWith(compareByDescending<KmEntry> { it.date }.thenByDescending { it.id })
        .map { it.date to it.km }

    @Test
    fun `no cars gives an empty list`() = runTest {
        assertThat(repository.observeCars().first()).isEmpty()
    }

    @Test
    fun `each car gets its own entries newest first and a car without entries gets none`() = runTest {
        val a = testCar(id = 1, plate = "A")
        val b = testCar(id = 2, plate = "B")
        cars.cars.value = listOf(a, b)
        val aOld = KmEntry(id = 1, carId = 1, km = 100, date = LocalDate(2026, 1, 1))
        val aNew = KmEntry(id = 2, carId = 1, km = 200, date = LocalDate(2026, 2, 1))
        val deletedCarEntry = KmEntry(id = 3, carId = 99, km = 999_999, date = LocalDate(2026, 3, 1))
        km.entries.value = listOf(aOld, aNew, deletedCarEntry)

        val observed = repository.observeCars().first()

        assertThat(observed).containsExactly(CarWithKm(a, listOf(aNew, aOld)), CarWithKm(b, emptyList()))
        assertThat(observed.first().latestKmEntry).isEqualTo(aNew)
        assertThat(observed.last().latestKmEntry).isNull()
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
    fun `adding a car returns its id and writes the oil change reading and the current km`() = runTest {
        cars.nextId = 7
        km.nextId = 500

        val result = repository.addCar(testCar(), currentKm = 89_400, today = today)

        assertThat(result).isEqualTo(Result.Success(7L))
        assertThat(kmOf(7)).containsExactly(today to 89_400, LocalDate(2026, 9, 1) to 84_000)
        assertThat(transactor.results).hasSize(1)
        assertThat(transactor.rolledBack).isFalse()
    }

    @Test
    fun `oil change reading is skipped when it is today or not lower than the current km`() = runTest {
        repository.addCar(testCar().copy(lastOilChangeDate = today), currentKm = 89_400, today = today)
        repository.addCar(testCar(plate = "B").copy(lastOilChangeKm = 89_400), currentKm = 89_400, today = today)

        assertThat(kmOf(100)).containsExactly(today to 89_400)
        assertThat(kmOf(101)).containsExactly(today to 89_400)
    }

    @Test
    fun `adding a car with MTV on starts at the next MTV half and with MTV off stores none`() = runTest {
        repository.addCar(testCar(plate = "A"), currentKm = 1, today = LocalDate(2027, 2, 1))
        repository.addCar(testCar(plate = "B").copy(isMtvEnabled = false), currentKm = 1, today = today)

        assertThat(cars.cars.value.map { it.mtvNextDueDate }).containsExactly(LocalDate(2027, 7, 31), null)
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
    fun `updating a car normalizes the plate keeps the MTV date and saves a higher km for today`() = runTest {
        val stored = testCar(id = 1).copy(mtvNextDueDate = LocalDate(2027, 1, 31))
        cars.cars.value = listOf(stored)
        km.entries.value = listOf(KmEntry(id = 1, carId = 1, km = 90_000, date = LocalDate(2026, 12, 1)))
        val edited = testCar(id = 1, plate = "06klm482").copy(name = "Renault Clio")

        assertThat(repository.updateCar(edited, currentKm = 91_000, today = today)).isEqualTo(Result.Success(Unit))

        assertThat(cars.cars.value.single())
            .isEqualTo(edited.copy(plate = "06 KLM 482", mtvNextDueDate = LocalDate(2027, 1, 31)))
        assertThat(kmOf(1)).containsExactly(today to 91_000, LocalDate(2026, 12, 1) to 90_000)
    }

    @Test
    fun `updating with an unchanged or lower km writes no km entry`() = runTest {
        cars.cars.value = listOf(testCar(id = 1))
        km.entries.value = listOf(KmEntry(id = 1, carId = 1, km = 90_000, date = LocalDate(2026, 12, 1)))

        repository.updateCar(testCar(id = 1), currentKm = 90_000, today = today)
        repository.updateCar(testCar(id = 1), currentKm = 80_000, today = today)

        assertThat(kmOf(1)).containsExactly(LocalDate(2026, 12, 1) to 90_000)
    }

    @Test
    fun `switching MTV on starts a date and switching it off clears it`() = runTest {
        cars.cars.value = listOf(testCar(id = 1).copy(isMtvEnabled = false))

        repository.updateCar(testCar(id = 1), currentKm = 1, today = today)
        assertThat(cars.cars.value.single().mtvNextDueDate).isEqualTo(LocalDate(2027, 1, 31))

        repository.updateCar(testCar(id = 1).copy(isMtvEnabled = false), currentKm = 1, today = today)
        assertThat(cars.cars.value.single().mtvNextDueDate).isNull()
    }

    @Test
    fun `updating a missing car returns not found`() = runTest {
        assertThat(repository.updateCar(testCar(id = 1), currentKm = 1, today = today))
            .isEqualTo(Result.Error(DataError.Local.NOT_FOUND))
    }

    @Test
    fun `update and delete pass errors through`() = runTest {
        cars.cars.value = listOf(testCar(id = 1))
        DataError.Local.entries.forEach { error ->
            cars.updateError = error
            cars.deleteError = error
            assertThat(repository.updateCar(testCar(id = 1), 1, today), name = "update $error").isEqualTo(Result.Error(error))
            assertThat(repository.deleteCar(1), name = "delete $error").isEqualTo(Result.Error(error))
        }
    }

    @Test
    fun `saving km on a day that already has an entry overwrites it`() = runTest {
        cars.cars.value = listOf(testCar(id = 1))
        km.entries.value = listOf(KmEntry(id = 1, carId = 1, km = 90_000, date = today))

        repository.saveKm(1, 90_500, today)
        repository.saveKm(1, 91_000, today.plusDays(1))

        assertThat(kmOf(1)).containsExactly(today.plusDays(1) to 91_000, today to 90_500)
    }

    @Test
    fun `mark done stores the car and the record and a higher km as an entry`() = runTest {
        val car = testCar(id = 1)
        cars.cars.value = listOf(car)
        km.entries.value = listOf(KmEntry(id = 1, carId = 1, km = 90_000, date = LocalDate(2026, 12, 1)))
        val rolled = car.copy(lastOilChangeKm = 90_400, lastOilChangeDate = today)
        val record = HistoryRecord(carId = 1, type = HistoryType.OIL_CHANGE, date = today, km = 90_400, note = "Shell")

        assertThat(repository.markDone(rolled, record)).isEqualTo(Result.Success(Unit))

        assertThat(cars.cars.value.single()).isEqualTo(rolled)
        assertThat(history.records.value.map { it.copy(id = 0) }).containsExactly(record)
        assertThat(kmOf(1)).containsExactly(today to 90_400, LocalDate(2026, 12, 1) to 90_000)
    }

    @Test
    fun `mark done dated before the newest km entry saves its higher km on the newest entry date`() = runTest {
        cars.cars.value = listOf(testCar(id = 1))
        km.entries.value = listOf(KmEntry(id = 1, carId = 1, km = 90_000, date = today))
        val record = HistoryRecord(carId = 1, type = HistoryType.INSURANCE, date = LocalDate(2026, 12, 1), km = 95_000, note = null)

        repository.markDone(testCar(id = 1), record)

        assertThat(kmOf(1)).containsExactly(today to 95_000)
    }

    @Test
    fun `mark done without km or with a lower km writes no km entry`() = runTest {
        cars.cars.value = listOf(testCar(id = 1))
        km.entries.value = listOf(KmEntry(id = 1, carId = 1, km = 90_000, date = LocalDate(2026, 12, 1)))

        repository.markDone(testCar(id = 1), HistoryRecord(carId = 1, type = HistoryType.KASKO, date = today, km = null, note = null))
        repository.markDone(testCar(id = 1), HistoryRecord(carId = 1, type = HistoryType.KASKO, date = today, km = 1, note = null))

        assertThat(kmOf(1)).containsExactly(LocalDate(2026, 12, 1) to 90_000)
        assertThat(history.records.value).hasSize(2)
    }

    @Test
    fun `failed history insert rolls back the mark done`() = runTest {
        cars.cars.value = listOf(testCar(id = 1))
        history.insertError = DataError.Local.DISK_FULL

        val result = repository.markDone(testCar(id = 1), HistoryRecord(carId = 1, type = HistoryType.KASKO, date = today, km = null, note = null))

        assertThat(result).isEqualTo(Result.Error(DataError.Local.DISK_FULL))
        assertThat(transactor.rolledBack).isTrue()
    }

    @Test
    fun `snapshot then restore undoes a mark done`() = runTest {
        val car = testCar(id = 1)
        cars.cars.value = listOf(car)
        val entry = KmEntry(id = 1, carId = 1, km = 90_000, date = LocalDate(2026, 12, 1))
        km.entries.value = listOf(entry)
        val snapshot = (repository.snapshot(1) as Result.Success).data
        assertThat(snapshot).isEqualTo(CarSnapshot(car, listOf(entry), emptyList()))

        repository.markDone(
            car.copy(insuranceEndDate = LocalDate(2028, 3, 14)),
            HistoryRecord(carId = 1, type = HistoryType.INSURANCE, date = today, km = 95_000, note = null),
        )
        assertThat(repository.restore(snapshot)).isEqualTo(Result.Success(Unit))

        assertThat(cars.cars.value.single()).isEqualTo(car)
        assertThat(km.entries.value).containsExactly(entry)
        assertThat(history.records.value).isEmpty()
    }

    @Test
    fun `snapshot of a missing car is not found`() = runTest {
        assertThat(repository.snapshot(42)).isEqualTo(Result.Error(DataError.Local.NOT_FOUND))
    }

    @Test
    fun `history records can be observed edited and deleted`() = runTest {
        val record = HistoryRecord(id = 1, carId = 1, type = HistoryType.KASKO, date = today, km = null, note = "typo")
        history.records.value = listOf(record)

        repository.updateHistoryRecord(record.copy(note = "fixed"))
        assertThat(repository.observeHistory(1).first().single().note).isEqualTo("fixed")

        assertThat(repository.deleteHistoryRecord(1)).isEqualTo(Result.Success(Unit))
        assertThat(repository.observeHistory(1).first()).isEmpty()
    }
}

private fun LocalDate.plusDays(days: Int): LocalDate =
    LocalDate.fromEpochDays(toEpochDays() + days)
