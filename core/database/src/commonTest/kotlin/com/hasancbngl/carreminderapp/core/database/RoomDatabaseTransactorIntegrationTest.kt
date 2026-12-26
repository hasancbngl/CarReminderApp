package com.hasancbngl.carreminderapp.core.database

import assertk.assertFailure
import assertk.assertThat
import assertk.assertions.hasMessage
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import assertk.assertions.isInstanceOf
import com.hasancbngl.carreminderapp.core.database.datasource.RoomCarDataSource
import com.hasancbngl.carreminderapp.core.database.datasource.RoomKmEntryDataSource
import com.hasancbngl.carreminderapp.core.domain.km.KmEntry
import com.hasancbngl.carreminderapp.core.domain.util.DataError
import com.hasancbngl.carreminderapp.core.domain.util.Result
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test

class RoomDatabaseTransactorIntegrationTest {

    private lateinit var db: CarReminderDatabase
    private lateinit var cars: RoomCarDataSource
    private lateinit var transactor: RoomDatabaseTransactor

    @BeforeTest
    fun setUp() {
        db = createInMemoryDatabase()
        cars = RoomCarDataSource(db.carDao())
        transactor = RoomDatabaseTransactor(db)
    }

    @AfterTest
    fun tearDown() {
        db.close()
    }

    @Test
    fun `success commits every write made inside the block`() = runTest {
        val result = transactor.inTransaction {
            cars.insertCar(car("A"))
            cars.insertCar(car("B"))
        }

        assertThat(result).isInstanceOf<Result.Success<Long>>()
        assertThat(cars.observeCars().first().map { it.plate }).isEqualTo(listOf("A", "B"))
    }

    @Test
    fun `error result rolls back earlier writes and is returned unchanged`() = runTest {
        val result = transactor.inTransaction<Unit, DataError.Local> {
            cars.insertCar(car("ROLLED BACK"))
            Result.Error(DataError.Local.DISK_FULL)
        }

        assertThat(result).isEqualTo(Result.Error(DataError.Local.DISK_FULL))
        assertThat(cars.observeCars().first()).isEmpty()
    }

    @Test
    fun `exception rolls back earlier writes and is rethrown`() = runTest {
        assertFailure {
            transactor.inTransaction<Unit, DataError.Local> {
                cars.insertCar(car("ROLLED BACK"))
                throw IllegalStateException("boom")
            }
        }.hasMessage("boom")

        assertThat(cars.observeCars().first()).isEmpty()
    }

    @Test
    fun `a failing write inside the block rolls back the writes before it`() = runTest {
        val km = RoomKmEntryDataSource(db.kmEntryDao())

        val result = transactor.inTransaction {
            cars.insertCar(car("ROLLED BACK"))
            km.insertEntry(KmEntry(carId = 999, km = 1, date = LocalDate(2026, 1, 1)))
        }

        assertThat(result).isInstanceOf<Result.Error<DataError.Local>>()
        assertThat(cars.observeCars().first()).isEmpty()
    }
}
