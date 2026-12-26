package com.hasancbngl.carreminderapp.core.data.car

import com.hasancbngl.carreminderapp.core.data.transaction.DatabaseTransactor
import com.hasancbngl.carreminderapp.core.domain.car.Car
import com.hasancbngl.carreminderapp.core.domain.car.CarLocalDataSource
import com.hasancbngl.carreminderapp.core.domain.car.CarRepository
import com.hasancbngl.carreminderapp.core.domain.car.CarWithKm
import com.hasancbngl.carreminderapp.core.domain.km.KmEntry
import com.hasancbngl.carreminderapp.core.domain.km.KmEntryLocalDataSource
import com.hasancbngl.carreminderapp.core.domain.util.DataError
import com.hasancbngl.carreminderapp.core.domain.util.EmptyResult
import com.hasancbngl.carreminderapp.core.domain.util.Result
import com.hasancbngl.carreminderapp.core.domain.util.map
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.datetime.LocalDate

/** Combines the stored cars with their km entries; the newest km entry is a car's current km. */
class LocalCarRepository(
    private val carDataSource: CarLocalDataSource,
    private val kmEntryDataSource: KmEntryLocalDataSource,
    private val transactor: DatabaseTransactor,
) : CarRepository {

    override fun observeCars(): Flow<List<CarWithKm>> = combine(
        carDataSource.observeCars(),
        kmEntryDataSource.observeLatestEntries(),
    ) { cars, latestEntries ->
        val latestByCar = latestEntries.associateBy { it.carId }
        cars.map { car -> CarWithKm(car = car, latestKmEntry = latestByCar[car.id]) }
    }.distinctUntilChanged()

    override fun observeCar(id: Long): Flow<CarWithKm?> = combine(
        carDataSource.observeCar(id),
        kmEntryDataSource.observeLatestEntry(id),
    ) { car, latestEntry ->
        car?.let { CarWithKm(car = it, latestKmEntry = latestEntry) }
    }.distinctUntilChanged()

    override suspend fun addCar(
        car: Car,
        currentKm: Int,
        today: LocalDate,
    ): Result<Long, DataError.Local> = transactor.inTransaction {
        when (val inserted = carDataSource.insertCar(car)) {
            is Result.Error -> inserted
            is Result.Success -> {
                val carId = inserted.data
                kmEntryDataSource
                    .insertEntry(KmEntry(carId = carId, km = currentKm, date = today))
                    .map { carId }
            }
        }
    }

    override suspend fun updateCar(car: Car): EmptyResult<DataError.Local> =
        carDataSource.updateCar(car)

    override suspend fun deleteCar(id: Long): EmptyResult<DataError.Local> =
        carDataSource.deleteCar(id)
}
