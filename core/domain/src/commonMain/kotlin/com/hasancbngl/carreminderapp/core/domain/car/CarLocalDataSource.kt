package com.hasancbngl.carreminderapp.core.domain.car

import com.hasancbngl.carreminderapp.core.domain.util.DataError
import com.hasancbngl.carreminderapp.core.domain.util.EmptyResult
import com.hasancbngl.carreminderapp.core.domain.util.Result
import kotlinx.coroutines.flow.Flow

/** On-device storage of cars. */
interface CarLocalDataSource {
    /** All cars, in the order they were added. */
    fun observeCars(): Flow<List<Car>>

    /** The car with [id], or `null` when it does not exist (e.g. after deletion). */
    fun observeCar(id: Long): Flow<Car?>

    /** The car with [id], or [DataError.Local.NOT_FOUND]. */
    suspend fun getCar(id: Long): Result<Car, DataError.Local>

    /**
     * Inserts a new car (its [Car.id] is ignored) and returns the generated id.
     * [DataError.Local.ALREADY_EXISTS] when another car has the same plate.
     */
    suspend fun insertCar(car: Car): Result<Long, DataError.Local>

    /**
     * Updates an existing car. [DataError.Local.NOT_FOUND] when no car has [Car.id],
     * [DataError.Local.ALREADY_EXISTS] when another car has the same plate.
     */
    suspend fun updateCar(car: Car): EmptyResult<DataError.Local>

    /**
     * Deletes the car with [id] together with its km entries and history records.
     * [DataError.Local.NOT_FOUND] when it does not exist.
     */
    suspend fun deleteCar(id: Long): EmptyResult<DataError.Local>
}
