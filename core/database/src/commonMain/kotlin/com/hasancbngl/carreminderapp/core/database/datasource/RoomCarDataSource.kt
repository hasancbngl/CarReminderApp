package com.hasancbngl.carreminderapp.core.database.datasource

import com.hasancbngl.carreminderapp.core.database.dao.CarDao
import com.hasancbngl.carreminderapp.core.database.mappers.toCar
import com.hasancbngl.carreminderapp.core.database.mappers.toCarEntity
import com.hasancbngl.carreminderapp.core.database.util.safeDatabaseCall
import com.hasancbngl.carreminderapp.core.domain.car.Car
import com.hasancbngl.carreminderapp.core.domain.car.CarLocalDataSource
import com.hasancbngl.carreminderapp.core.domain.util.DataError
import com.hasancbngl.carreminderapp.core.domain.util.EmptyResult
import com.hasancbngl.carreminderapp.core.domain.util.Result
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RoomCarDataSource(
    private val carDao: CarDao,
) : CarLocalDataSource {

    override fun observeCars(): Flow<List<Car>> =
        carDao.observeAll().map { cars -> cars.map { it.toCar() } }

    override fun observeCar(id: Long): Flow<Car?> =
        carDao.observeById(id).map { it?.toCar() }

    override suspend fun getCar(id: Long): Result<Car, DataError.Local> =
        when (val result = safeDatabaseCall { carDao.getById(id) }) {
            is Result.Error -> result
            is Result.Success -> result.data?.let { Result.Success(it.toCar()) }
                ?: Result.Error(DataError.Local.NOT_FOUND)
        }

    override suspend fun insertCar(car: Car): Result<Long, DataError.Local> =
        safeDatabaseCall { carDao.insert(car.copy(id = 0).toCarEntity()) }

    override suspend fun updateCar(car: Car): EmptyResult<DataError.Local> =
        safeDatabaseCall { carDao.update(car.toCarEntity()) }.requireRowChanged()

    override suspend fun deleteCar(id: Long): EmptyResult<DataError.Local> =
        safeDatabaseCall { carDao.deleteById(id) }.requireRowChanged()
}

/** 0 changed rows means the row did not exist. */
internal fun Result<Int, DataError.Local>.requireRowChanged(): EmptyResult<DataError.Local> = when (this) {
    is Result.Error -> this
    is Result.Success -> if (data == 0) Result.Error(DataError.Local.NOT_FOUND) else Result.Success(Unit)
}
