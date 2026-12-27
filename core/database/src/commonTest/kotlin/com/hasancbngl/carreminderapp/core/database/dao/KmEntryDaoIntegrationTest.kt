package com.hasancbngl.carreminderapp.core.database.dao

import assertk.assertFailure
import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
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
    fun entriesAreNewestFirstByDateEvenIfABackDatedEntryIsSavedLater() = runTest {
        val car = db.carDao().insert(carEntity())
        kmDao.insert(kmEntryEntity(car, 90_000, LocalDate(2026, 12, 20)))
        kmDao.insert(kmEntryEntity(car, 89_000, LocalDate(2026, 12, 1)))

        assertThat(kmDao.observeForCar(car).first().map { it.km }).containsExactly(90_000, 89_000)
        assertThat(kmDao.getForCar(car).map { it.km }).containsExactly(90_000, 89_000)
    }

    @Test
    fun onTheSameDateTheEntrySavedLastComesFirst() = runTest {
        val car = db.carDao().insert(carEntity())
        val date = LocalDate(2026, 12, 18)
        kmDao.insert(kmEntryEntity(car, 89_400, date))
        kmDao.insert(kmEntryEntity(car, 89_450, date))

        assertThat(kmDao.observeForCar(car).first().map { it.km }).containsExactly(89_450, 89_400)
    }

    @Test
    fun allEntriesAreGroupedByCarAndNewestFirstWithinACar() = runTest {
        val a = db.carDao().insert(carEntity(plate = "A"))
        val b = db.carDao().insert(carEntity(plate = "B"))
        kmDao.insert(kmEntryEntity(b, 5_000, LocalDate(2026, 12, 5)))
        kmDao.insert(kmEntryEntity(a, 100, LocalDate(2026, 12, 1)))
        kmDao.insert(kmEntryEntity(a, 300, LocalDate(2026, 12, 10)))

        assertThat(kmDao.observeAll().first().map { it.carId to it.km })
            .containsExactly(a to 300, a to 100, b to 5_000)
    }

    @Test
    fun updateChangesTheEntryAndAMissingEntryReportsZeroRows() = runTest {
        val car = db.carDao().insert(carEntity())
        val id = kmDao.insert(kmEntryEntity(car, 1, LocalDate(2026, 1, 1)))

        assertThat(kmDao.update(kmEntryEntity(car, 2, LocalDate(2026, 1, 1)).copy(id = id))).isEqualTo(1)
        assertThat(kmDao.getForCar(car).map { it.km }).containsExactly(2)
        assertThat(kmDao.update(kmEntryEntity(car, 2, LocalDate(2026, 1, 1)).copy(id = 99))).isEqualTo(0)
    }

    @Test
    fun deleteForCarRemovesOnlyThatCarsEntriesAndInsertAllKeepsIds() = runTest {
        val a = db.carDao().insert(carEntity(plate = "A"))
        val b = db.carDao().insert(carEntity(plate = "B"))
        kmDao.insert(kmEntryEntity(a, 1, LocalDate(2026, 1, 1)))
        kmDao.insert(kmEntryEntity(b, 2, LocalDate(2026, 1, 1)))

        kmDao.deleteForCar(a)
        kmDao.insertAll(listOf(kmEntryEntity(a, 7, LocalDate(2026, 2, 1)).copy(id = 70)))

        assertThat(kmDao.getForCar(a).map { it.id to it.km }).containsExactly(70L to 7)
        assertThat(kmDao.getForCar(b).map { it.km }).containsExactly(2)
    }

    @Test
    fun carWithoutEntriesHasAnEmptyList() = runTest {
        val car = db.carDao().insert(carEntity())

        assertThat(kmDao.observeForCar(car).first()).isEmpty()
    }

    @Test
    fun entryForACarThatDoesNotExistIsRejectedByTheForeignKey() = runTest {
        assertFailure { kmDao.insert(kmEntryEntity(carId = 42, km = 1, date = LocalDate(2026, 1, 1))) }
    }
}
