package com.hasancbngl.carreminderapp.core.database.dao

import assertk.assertFailure
import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import assertk.assertions.isNull
import com.hasancbngl.carreminderapp.core.database.CarReminderDatabase
import com.hasancbngl.carreminderapp.core.database.carEntity
import com.hasancbngl.carreminderapp.core.database.createInMemoryDatabase
import com.hasancbngl.carreminderapp.core.database.kmEntryEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test

class KmEntryDaoIntegrationTest {

    private lateinit var db: CarReminderDatabase
    private val kmDao get() = db.kmEntryDao()

    @BeforeTest
    fun setUp() {
        db = createInMemoryDatabase()
    }

    @AfterTest
    fun tearDown() {
        db.close()
    }

    @Test
    fun `latest entry is the one with the latest date even if saved earlier`() = runTest {
        val car = db.carDao().insert(carEntity())
        kmDao.insert(kmEntryEntity(car, 90_000, LocalDate(2026, 12, 20)))
        kmDao.insert(kmEntryEntity(car, 89_000, LocalDate(2026, 12, 1))) // back-dated entry saved later

        assertThat(kmDao.observeLatestForCar(car).first()?.km).isEqualTo(90_000)
        assertThat(kmDao.observeLatestPerCar().first().map { it.km }).containsExactly(90_000)
    }

    @Test
    fun `on the same date the entry saved last wins`() = runTest {
        val car = db.carDao().insert(carEntity())
        val date = LocalDate(2026, 12, 18)
        kmDao.insert(kmEntryEntity(car, 89_400, date))
        kmDao.insert(kmEntryEntity(car, 89_450, date))

        assertThat(kmDao.observeLatestForCar(car).first()?.km).isEqualTo(89_450)
        assertThat(kmDao.observeLatestPerCar().first().map { it.km }).containsExactly(89_450)
    }

    @Test
    fun `latest per car returns exactly one entry per car and skips cars without entries`() = runTest {
        val a = db.carDao().insert(carEntity(plate = "A"))
        val b = db.carDao().insert(carEntity(plate = "B"))
        db.carDao().insert(carEntity(plate = "NO KM"))
        kmDao.insert(kmEntryEntity(a, 100, LocalDate(2026, 12, 1)))
        kmDao.insert(kmEntryEntity(b, 5_000, LocalDate(2026, 12, 5)))
        kmDao.insert(kmEntryEntity(a, 300, LocalDate(2026, 12, 10)))
        kmDao.insert(kmEntryEntity(b, 4_000, LocalDate(2026, 11, 1)))

        val latest = kmDao.observeLatestPerCar().first()

        assertThat(latest.map { it.carId to it.km }).containsExactly(a to 300, b to 5_000)
    }

    @Test
    fun `car without entries has no latest entry`() = runTest {
        val car = db.carDao().insert(carEntity())

        assertThat(kmDao.observeLatestForCar(car).first()).isNull()
        assertThat(kmDao.observeLatestPerCar().first()).isEmpty()
    }

    @Test
    fun `entries of a car are listed newest first`() = runTest {
        val car = db.carDao().insert(carEntity())
        kmDao.insert(kmEntryEntity(car, 1, LocalDate(2026, 1, 1)))
        kmDao.insert(kmEntryEntity(car, 3, LocalDate(2026, 3, 1)))
        kmDao.insert(kmEntryEntity(car, 2, LocalDate(2026, 2, 1)))

        assertThat(kmDao.observeForCar(car).first().map { it.km }).containsExactly(3, 2, 1)
    }

    @Test
    fun `entry for a car that does not exist is rejected by the foreign key`() = runTest {
        assertFailure { kmDao.insert(kmEntryEntity(carId = 42, km = 1, date = LocalDate(2026, 1, 1))) }
    }
}
