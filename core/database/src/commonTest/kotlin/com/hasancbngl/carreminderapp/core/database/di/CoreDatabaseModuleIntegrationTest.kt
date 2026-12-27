package com.hasancbngl.carreminderapp.core.database.di

import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEqualTo
import assertk.assertions.isNull
import com.hasancbngl.carreminderapp.core.data.di.coreDataModule
import com.hasancbngl.carreminderapp.core.database.CarReminderDatabase
import com.hasancbngl.carreminderapp.core.database.car
import com.hasancbngl.carreminderapp.core.database.inMemoryDatabaseBuilder
import com.hasancbngl.carreminderapp.core.domain.car.CarRepository
import com.hasancbngl.carreminderapp.core.domain.util.DataError
import com.hasancbngl.carreminderapp.core.domain.util.Result
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
import org.koin.dsl.module
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test

/** Resolves the real Koin graph (with an in-memory builder) and drives the repository end to end. */
class CoreDatabaseModuleIntegrationTest {

    private lateinit var repository: CarRepository
    private lateinit var database: CarReminderDatabase

    @BeforeTest
    fun setUp() {
        val koin = startKoin {
            allowOverride(true)
            modules(
                coreDatabaseModule,
                coreDataModule,
                module { single { inMemoryDatabaseBuilder() } },
            )
        }.koin
        repository = koin.get()
        database = koin.get()
    }

    @AfterTest
    fun tearDown() {
        database.close()
        stopKoin()
    }

    @Test
    fun carAddedThroughTheRepositoryIsReadBackWithItsCurrentKmAndDeletedAgain() = runTest {
        val today = LocalDate(2026, 12, 26)

        val id = (repository.addCar(car(), currentKm = 89_400, today = today) as Result.Success).data

        val stored = repository.observeCar(id).first()
        assertThat(stored?.car).isEqualTo(car().copy(id = id, mtvNextDueDate = LocalDate(2027, 1, 31)))
        assertThat(stored?.latestKmEntry?.km).isEqualTo(89_400)
        assertThat(stored?.latestKmEntry?.date).isEqualTo(today)

        assertThat(repository.deleteCar(id)).isEqualTo(Result.Success(Unit))
        assertThat(repository.observeCar(id).first()).isNull()
    }

    @Test
    fun plateTypedDifferentlyIsStillADuplicateAndLeavesNoKmEntryBehind() = runTest {
        val today = LocalDate(2026, 12, 26)
        val first = (repository.addCar(car("34 ABC 123"), currentKm = 1_000, today = today) as Result.Success).data

        val duplicate = repository.addCar(car("34abc123"), currentKm = 2_000, today = today)

        assertThat(duplicate).isEqualTo(Result.Error(DataError.Local.ALREADY_EXISTS))
        assertThat(repository.observeCars().first().map { it.car.id }).containsExactly(first)
        assertThat(database.kmEntryDao().observeAll().first().map { it.km }).containsExactly(1_000)
    }
}
