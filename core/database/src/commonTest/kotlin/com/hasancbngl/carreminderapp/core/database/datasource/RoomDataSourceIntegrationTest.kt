package com.hasancbngl.carreminderapp.core.database.datasource

import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEqualTo
import assertk.assertions.isInstanceOf
import assertk.assertions.isNotEqualTo
import assertk.assertions.isNull
import com.hasancbngl.carreminderapp.core.database.CarReminderDatabase
import com.hasancbngl.carreminderapp.core.database.car
import com.hasancbngl.carreminderapp.core.database.createInMemoryDatabase
import com.hasancbngl.carreminderapp.core.domain.history.HistoryRecord
import com.hasancbngl.carreminderapp.core.domain.history.HistoryType
import com.hasancbngl.carreminderapp.core.domain.km.KmEntry
import com.hasancbngl.carreminderapp.core.domain.util.DataError
import com.hasancbngl.carreminderapp.core.domain.util.Result
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test

class RoomDataSourceIntegrationTest {

    private lateinit var db: CarReminderDatabase
    private lateinit var cars: RoomCarDataSource
    private lateinit var km: RoomKmEntryDataSource

    @BeforeTest
    fun setUp() {
        db = createInMemoryDatabase()
        cars = RoomCarDataSource(db.carDao())
        km = RoomKmEntryDataSource(db.kmEntryDao())
    }

    @AfterTest
    fun tearDown() {
        db.close()
    }

    private suspend fun insert(plate: String = "34 ABC 123"): Long =
        (cars.insertCar(car(plate)) as Result.Success).data

    @Test
    fun insertedCarIsObservedAsTheSameDomainCarWithItsNewId() = runTest {
        val id = insert()

        assertThat(cars.observeCar(id).first()).isEqualTo(car().copy(id = id))
        assertThat(cars.observeCars().first().map { it.id }).containsExactly(id)
    }

    @Test
    fun insertIgnoresAnIdAlreadySetOnTheCarSoItNeverOverwritesAnotherCar() = runTest {
        val existing = insert("FIRST")

        val result = cars.insertCar(car("SECOND").copy(id = existing))

        val newId = (result as Result.Success).data
        assertThat(newId).isNotEqualTo(existing)
        assertThat(cars.observeCar(existing).first()?.plate).isEqualTo("FIRST")
    }

    @Test
    fun updateAndDeleteOfAMissingCarReturnNotFound() = runTest {
        assertThat(cars.updateCar(car().copy(id = 42))).isEqualTo(Result.Error(DataError.Local.NOT_FOUND))
        assertThat(cars.deleteCar(42)).isEqualTo(Result.Error(DataError.Local.NOT_FOUND))
    }

    @Test
    fun updateAndDeleteOfAnExistingCarSucceed() = runTest {
        val id = insert()
        val edited = car().copy(id = id, name = "Renault Clio", isMtvEnabled = false)

        assertThat(cars.updateCar(edited)).isEqualTo(Result.Success(Unit))
        assertThat(cars.observeCar(id).first()).isEqualTo(edited)
        assertThat(cars.deleteCar(id)).isEqualTo(Result.Success(Unit))
        assertThat(cars.observeCar(id).first()).isNull()
    }

    @Test
    fun secondCarWithTheSamePlateIsRejectedWithAlreadyExists() = runTest {
        insert("34 ABC 123")

        assertThat(cars.insertCar(car("34 ABC 123"))).isEqualTo(Result.Error(DataError.Local.ALREADY_EXISTS))
        assertThat(cars.observeCars().first().map { it.plate }).containsExactly("34 ABC 123")
    }

    @Test
    fun updatingACarToAnotherCarsPlateIsRejectedAndKeepsTheOldPlate() = runTest {
        insert("34 ABC 123")
        val other = insert("06 KLM 482")

        val result = cars.updateCar(car("34 ABC 123").copy(id = other))

        assertThat(result).isEqualTo(Result.Error(DataError.Local.ALREADY_EXISTS))
        assertThat(cars.observeCar(other).first()?.plate).isEqualTo("06 KLM 482")
    }

    @Test
    fun updatingACarWhileKeepingItsOwnPlateSucceeds() = runTest {
        val id = insert("34 ABC 123")

        assertThat(cars.updateCar(car("34 ABC 123").copy(id = id, name = "Renault Clio")))
            .isEqualTo(Result.Success(Unit))
    }

    @Test
    fun plateOfADeletedCarCanBeUsedAgain() = runTest {
        val sold = insert("34 ABC 123")
        cars.deleteCar(sold)

        assertThat(cars.insertCar(car("34 ABC 123"))).isInstanceOf<Result.Success<Long>>()
    }

    @Test
    fun kmEntryIsStoredAndListedNewestFirst() = runTest {
        val id = insert()
        val older = KmEntry(carId = id, km = 89_000, date = LocalDate(2026, 12, 1))
        val newer = KmEntry(carId = id, km = 89_400, date = LocalDate(2026, 12, 18))

        val olderId = (km.insertEntry(older) as Result.Success).data
        val newerId = (km.insertEntry(newer) as Result.Success).data

        val expected = listOf(newer.copy(id = newerId), older.copy(id = olderId))
        assertThat(km.observeEntries(id).first()).isEqualTo(expected)
        assertThat(km.observeAllEntries().first()).isEqualTo(expected)
        assertThat(km.getEntries(id)).isEqualTo(Result.Success(expected))
    }

    @Test
    fun updatingAMissingKmEntryReturnsNotFound() = runTest {
        val id = insert()

        assertThat(km.updateEntry(KmEntry(id = 9, carId = id, km = 1, date = LocalDate(2026, 1, 1))))
            .isEqualTo(Result.Error(DataError.Local.NOT_FOUND))
    }

    @Test
    fun replacingKmEntriesPutsBackExactlyTheGivenEntriesWithTheirIds() = runTest {
        val id = insert()
        km.insertEntry(KmEntry(carId = id, km = 1, date = LocalDate(2026, 1, 1)))
        val restored = listOf(KmEntry(id = 40, carId = id, km = 5, date = LocalDate(2026, 2, 1)))

        assertThat(km.replaceEntries(id, restored)).isEqualTo(Result.Success(Unit))
        assertThat(km.observeEntries(id).first()).isEqualTo(restored)
    }

    @Test
    fun getCarReturnsTheCarOrNotFound() = runTest {
        val id = insert()

        assertThat(cars.getCar(id)).isEqualTo(Result.Success(car().copy(id = id)))
        assertThat(cars.getCar(42)).isEqualTo(Result.Error(DataError.Local.NOT_FOUND))
    }

    @Test
    fun historyRecordsCanBeInsertedUpdatedDeletedAndReplaced() = runTest {
        val history = RoomHistoryRecordDataSource(db.historyRecordDao())
        val id = insert()
        val record = HistoryRecord(carId = id, type = HistoryType.OIL_CHANGE, date = LocalDate(2026, 9, 1), km = 84_000, note = "Shell")

        val recordId = (history.insertRecord(record) as Result.Success).data
        val edited = record.copy(id = recordId, note = "Castrol")
        assertThat(history.updateRecord(edited)).isEqualTo(Result.Success(Unit))
        assertThat(history.getRecords(id)).isEqualTo(Result.Success(listOf(edited)))

        assertThat(history.deleteRecord(recordId)).isEqualTo(Result.Success(Unit))
        assertThat(history.deleteRecord(recordId)).isEqualTo(Result.Error(DataError.Local.NOT_FOUND))
        assertThat(history.updateRecord(edited)).isEqualTo(Result.Error(DataError.Local.NOT_FOUND))

        assertThat(history.replaceRecords(id, listOf(edited))).isEqualTo(Result.Success(Unit))
        assertThat(history.observeRecords(id).first()).isEqualTo(listOf(edited))
    }

    @Test
    fun kmEntryForAMissingCarIsReturnedAsAnErrorInsteadOfThrown() = runTest {
        val result = km.insertEntry(KmEntry(carId = 42, km = 1, date = LocalDate(2026, 1, 1)))

        assertThat(result).isInstanceOf<Result.Error<DataError.Local>>()
    }
}
