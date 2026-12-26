package com.hasancbngl.carreminderapp.core.domain.car

import com.hasancbngl.carreminderapp.core.domain.util.DataError
import com.hasancbngl.carreminderapp.core.domain.util.EmptyResult
import com.hasancbngl.carreminderapp.core.domain.util.Result
import kotlinx.coroutines.flow.Flow
import kotlinx.datetime.LocalDate

/** Cars together with their current km. Used by the screens that show or edit cars. */
interface CarRepository {
    /** All cars with their newest km entry, in the order they were added. */
    fun observeCars(): Flow<List<CarWithKm>>

    /** The car with [id] and its newest km entry, or `null` when it does not exist. */
    fun observeCar(id: Long): Flow<CarWithKm?>

    /**
     * Saves a new car and its first km entry ([currentKm] on [today]) atomically.
     * Returns the new car id.
     */
    suspend fun addCar(car: Car, currentKm: Int, today: LocalDate): Result<Long, DataError.Local>

    /** Updates an existing car. [DataError.Local.NOT_FOUND] when it does not exist. */
    suspend fun updateCar(car: Car): EmptyResult<DataError.Local>

    /** Deletes a car, its km entries and its history. */
    suspend fun deleteCar(id: Long): EmptyResult<DataError.Local>
}
