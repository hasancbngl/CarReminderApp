package com.hasancbngl.carreminderapp.core.database.dao

import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import com.hasancbngl.carreminderapp.core.database.CarReminderDatabase
import com.hasancbngl.carreminderapp.core.database.carEntity
import com.hasancbngl.carreminderapp.core.database.createInMemoryDatabase
import com.hasancbngl.carreminderapp.core.database.historyRecordEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test

class HistoryRecordDaoIntegrationTest {

    private lateinit var db: CarReminderDatabase
    private val historyDao get() = db.historyRecordDao()

    @BeforeTest
    fun setUp() {
        db = createInMemoryDatabase()
    }

    @AfterTest
    fun tearDown() {
        db.close()
    }

    @Test
    fun `records are newest first and same-date records show the one saved last first`() = runTest {
        val car = db.carDao().insert(carEntity())
        historyDao.insert(historyRecordEntity(car, LocalDate(2026, 1, 31), note = "old"))
        historyDao.insert(historyRecordEntity(car, LocalDate(2026, 7, 31), note = "same day 1"))
        historyDao.insert(historyRecordEntity(car, LocalDate(2026, 7, 31), note = "same day 2"))
        historyDao.insert(historyRecordEntity(car, LocalDate(2025, 12, 1), note = "older, saved last"))

        assertThat(historyDao.observeForCar(car).first().map { it.note })
            .containsExactly("same day 2", "same day 1", "old", "older, saved last")
    }

    @Test
    fun `only the requested car's records are returned`() = runTest {
        val a = db.carDao().insert(carEntity(plate = "A"))
        val b = db.carDao().insert(carEntity(plate = "B"))
        historyDao.insert(historyRecordEntity(b, LocalDate(2026, 1, 1)))

        assertThat(historyDao.observeForCar(a).first()).isEmpty()
    }

    @Test
    fun `edit changes the record and a missing record reports zero rows`() = runTest {
        val car = db.carDao().insert(carEntity())
        val id = historyDao.insert(historyRecordEntity(car, LocalDate(2026, 1, 1), note = "typo"))
        val fixed = historyRecordEntity(car, LocalDate(2026, 1, 2), type = "KASKO", note = "fixed")
            .copy(id = id, km = 94_100)

        assertThat(historyDao.update(fixed)).isEqualTo(1)
        assertThat(historyDao.observeForCar(car).first()).containsExactly(fixed)
        assertThat(historyDao.update(fixed.copy(id = 99))).isEqualTo(0)
    }

    @Test
    fun `deleting a record removes only that record`() = runTest {
        val car = db.carDao().insert(carEntity())
        val gone = historyDao.insert(historyRecordEntity(car, LocalDate(2026, 1, 1), note = "gone"))
        historyDao.insert(historyRecordEntity(car, LocalDate(2026, 2, 1), note = "kept"))

        assertThat(historyDao.deleteById(gone)).isEqualTo(1)
        assertThat(historyDao.observeForCar(car).first().map { it.note }).containsExactly("kept")
        assertThat(historyDao.deleteById(gone)).isEqualTo(0)
    }
}
