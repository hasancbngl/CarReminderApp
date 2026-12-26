package com.hasancbngl.carreminderapp.core.database.di

import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isNull
import com.hasancbngl.carreminderapp.core.data.di.coreDataModule
import com.hasancbngl.carreminderapp.core.database.CarReminderDatabase
import com.hasancbngl.carreminderapp.core.database.car
import com.hasancbngl.carreminderapp.core.database.inMemoryDatabaseBuilder
import com.hasancbngl.carreminderapp.core.domain.car.CarRepository
import com.hasancbngl.carreminderapp.core.domain.util.Result
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
import org.koin.dsl.module
import org.koin.mp.KoinPlatform
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test

/** Resolves the real Koin graph (with an in-memory builder) and drives the repository end to end. */
class CoreDatabaseModuleIntegrationTest {

    private lateinit var repository: CarRepository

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
    }

    @AfterTest
    fun tearDown() {
        KoinPlatform.getKoin().get<CarReminderDatabase>().close()
        stopKoin()
    }

    @Test
    fun `car added through the repository is read back with its current km and deleted again`() = runTest {
        val today = LocalDate(2026, 12, 26)

        val id = (repository.addCar(car(), currentKm = 89_400, today = today) as Result.Success).data

        val stored = repository.observeCar(id).first()
        assertThat(stored?.car).isEqualTo(car().copy(id = id))
        assertThat(stored?.latestKmEntry?.km).isEqualTo(89_400)
        assertThat(stored?.latestKmEntry?.date).isEqualTo(today)

        assertThat(repository.deleteCar(id)).isEqualTo(Result.Success(Unit))
        assertThat(repository.observeCar(id).first()).isNull()
    }
}
