package com.hasancbngl.carreminderapp.core.domain.car

import com.hasancbngl.carreminderapp.core.domain.history.HistoryRecord
import com.hasancbngl.carreminderapp.core.domain.util.DataError
import com.hasancbngl.carreminderapp.core.domain.util.EmptyResult
import com.hasancbngl.carreminderapp.core.domain.util.Result
import kotlinx.coroutines.flow.Flow
import kotlinx.datetime.LocalDate

/** Cars with their km entries and history. Every multi-row write is atomic. */
interface CarRepository {
    /** All cars with their km entries, in the order they were added. */
    fun observeCars(): Flow<List<CarWithKm>>

    /** The car with [id] and its km entries, or `null` when it does not exist. */
    fun observeCar(id: Long): Flow<CarWithKm?>

    /** The history of [carId], newest first. */
    fun observeHistory(carId: Long): Flow<List<HistoryRecord>>

    /**
     * Saves a new car and its first km entry ([currentKm] on [today]). When the last oil change
     * was before [today] at a lower km, that reading is saved as an earlier entry too, so the oil
     * estimate can start right away. The plate is normalized (see [normalizePlate]) and the MTV
     * due date is set when MTV is on. Returns the new car id, or [DataError.Local.ALREADY_EXISTS]
     * when another car has the same plate.
     */
    suspend fun addCar(car: Car, currentKm: Int, today: LocalDate): Result<Long, DataError.Local>

    /**
     * Updates an existing car (plate normalized, MTV due date set when MTV was switched on,
     * cleared when switched off). A [currentKm] above the newest entry is saved for [today].
     * [DataError.Local.NOT_FOUND] when the car does not exist, [DataError.Local.ALREADY_EXISTS]
     * when another car has the same plate.
     */
    suspend fun updateCar(car: Car, currentKm: Int, today: LocalDate): EmptyResult<DataError.Local>

    /** Deletes a car, its km entries and its history. */
    suspend fun deleteCar(id: Long): EmptyResult<DataError.Local>

    /** Saves [km] for [carId] on [date]; an entry already saved on [date] is overwritten. */
    suspend fun saveKm(carId: Long, km: Int, date: LocalDate): EmptyResult<DataError.Local>

    /**
     * Saves a mark-done: stores [updatedCar] (its rolled-forward due date) and [record], and
     * saves the record's km as a km entry when it is higher than the car's current km.
     */
    suspend fun markDone(updatedCar: Car, record: HistoryRecord): EmptyResult<DataError.Local>

    suspend fun updateHistoryRecord(record: HistoryRecord): EmptyResult<DataError.Local>

    suspend fun deleteHistoryRecord(id: Long): EmptyResult<DataError.Local>

    /** Everything stored for [carId], to undo a later change with [restore]. */
    suspend fun snapshot(carId: Long): Result<CarSnapshot, DataError.Local>

    /** Puts a car, its km entries and its history back as they were in [snapshot]. */
    suspend fun restore(snapshot: CarSnapshot): EmptyResult<DataError.Local>
}
