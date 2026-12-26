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
    fun `inserted car is observed as the same domain car with its new id`() = runTest {
        val id = insert()

        assertThat(cars.observeCar(id).first()).isEqualTo(car().copy(id = id))
        assertThat(cars.observeCars().first().map { it.id }).containsExactly(id)
    }

    @Test
    fun `insert ignores an id already set on the car so it never overwrites another car`() = runTest {
        val existing = insert("FIRST")

        val result = cars.insertCar(car("SECOND").copy(id = existing))

        val newId = (result as Result.Success).data
        assertThat(newId).isNotEqualTo(existing)
        assertThat(cars.observeCar(existing).first()?.plate).isEqualTo("FIRST")
    }

    @Test
    fun `update and delete of a missing car return NOT_FOUND`() = runTest {
        assertThat(cars.updateCar(car().copy(id = 42))).isEqualTo(Result.Error(DataError.Local.NOT_FOUND))
        assertThat(cars.deleteCar(42)).isEqualTo(Result.Error(DataError.Local.NOT_FOUND))
    }

    @Test
    fun `update and delete of an existing car succeed`() = runTest {
        val id = insert()
        val edited = car().copy(id = id, name = "Renault Clio", isMtvEnabled = false)

        assertThat(cars.updateCar(edited)).isEqualTo(Result.Success(Unit))
        assertThat(cars.observeCar(id).first()).isEqualTo(edited)
        assertThat(cars.deleteCar(id)).isEqualTo(Result.Success(Unit))
        assertThat(cars.observeCar(id).first()).isNull()
    }

    @Test
    fun `km entry is stored and becomes the latest entry`() = runTest {
        val id = insert()
        val entry = KmEntry(carId = id, km = 89_400, date = LocalDate(2026, 12, 18))

        val entryId = (km.insertEntry(entry) as Result.Success).data

        assertThat(km.observeLatestEntry(id).first()).isEqualTo(entry.copy(id = entryId))
        assertThat(km.observeLatestEntries().first()).containsExactly(entry.copy(id = entryId))
    }

    @Test
    fun `km entry for a missing car is returned as an error instead of thrown`() = runTest {
        val result = km.insertEntry(KmEntry(carId = 42, km = 1, date = LocalDate(2026, 1, 1)))

        assertThat(result).isInstanceOf<Result.Error<DataError.Local>>()
    }
}
