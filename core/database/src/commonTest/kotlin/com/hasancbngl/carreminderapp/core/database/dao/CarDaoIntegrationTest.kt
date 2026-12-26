package com.hasancbngl.carreminderapp.core.database.dao

import app.cash.turbine.test
import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import assertk.assertions.isNull
import com.hasancbngl.carreminderapp.core.database.CarReminderDatabase
import com.hasancbngl.carreminderapp.core.database.carEntity
import com.hasancbngl.carreminderapp.core.database.createInMemoryDatabase
import com.hasancbngl.carreminderapp.core.database.historyRecordEntity
import com.hasancbngl.carreminderapp.core.database.kmEntryEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test

class CarDaoIntegrationTest {

    private lateinit var db: CarReminderDatabase
    private val carDao get() = db.carDao()

    @BeforeTest
    fun setUp() {
        db = createInMemoryDatabase()
    }

    @AfterTest
    fun tearDown() {
        db.close()
    }

    @Test
    fun `inserted car is read back with every field including nulls and unicode`() = runTest {
        val car = carEntity(plate = "06 İĞŞ 07", name = "Işıl 🚗👨‍👩‍👧‍👦").copy(
            kaskoEndDate = null,
            oilChangeTimeLimitMonths = null,
            mtvJulyPaidYear = null,
        )
        val id = carDao.insert(car)

        assertThat(carDao.observeById(id).first()).isEqualTo(car.copy(id = id))
    }

    @Test
    fun `cars are listed in insertion order`() = runTest {
        val first = carDao.insert(carEntity(plate = "B"))
        val second = carDao.insert(carEntity(plate = "A"))

        assertThat(carDao.observeAll().first().map { it.id }).containsExactly(first, second)
    }

    @Test
    fun `observing all cars emits again after a change`() = runTest {
        carDao.observeAll().test {
            assertThat(awaitItem()).isEmpty()
            val id = carDao.insert(carEntity())
            assertThat(awaitItem().map { it.id }).containsExactly(id)
            carDao.deleteById(id)
            assertThat(awaitItem()).isEmpty()
        }
    }

    @Test
    fun `update changes the stored row and reports one row`() = runTest {
        val id = carDao.insert(carEntity())
        val edited = carEntity(name = "Renault Clio").copy(id = id, isMtvEnabled = false)

        assertThat(carDao.update(edited)).isEqualTo(1)
        assertThat(carDao.observeById(id).first()).isEqualTo(edited)
    }

    @Test
    fun `update of a missing car reports zero rows`() = runTest {
        assertThat(carDao.update(carEntity().copy(id = 42))).isEqualTo(0)
    }

    @Test
    fun `deleting a car cascades to its km entries and history but not other cars`() = runTest {
        val sold = carDao.insert(carEntity(plate = "SOLD"))
        val kept = carDao.insert(carEntity(plate = "KEPT"))
        val date = LocalDate(2026, 12, 18)
        db.kmEntryDao().insert(kmEntryEntity(sold, 1_000, date))
        db.kmEntryDao().insert(kmEntryEntity(kept, 2_000, date))
        db.historyRecordDao().insert(historyRecordEntity(sold, date))
        db.historyRecordDao().insert(historyRecordEntity(kept, date))

        assertThat(carDao.deleteById(sold)).isEqualTo(1)

        assertThat(carDao.observeById(sold).first()).isNull()
        assertThat(db.kmEntryDao().observeForCar(sold).first()).isEmpty()
        assertThat(db.historyRecordDao().observeForCar(sold).first()).isEmpty()
        assertThat(db.kmEntryDao().observeForCar(kept).first().map { it.km }).containsExactly(2_000)
        assertThat(db.historyRecordDao().observeForCar(kept).first().map { it.carId }).containsExactly(kept)
    }

    @Test
    fun `deleting a missing car reports zero rows`() = runTest {
        assertThat(carDao.deleteById(42)).isEqualTo(0)
    }
}
