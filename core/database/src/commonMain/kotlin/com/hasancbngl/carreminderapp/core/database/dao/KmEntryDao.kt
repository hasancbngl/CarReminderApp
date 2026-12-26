package com.hasancbngl.carreminderapp.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.hasancbngl.carreminderapp.core.database.entity.KmEntryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface KmEntryDao {
    @Insert
    suspend fun insert(entry: KmEntryEntity): Long

    /** The newest entry of every car: latest date, and on the same date the one saved last. */
    @Query(
        """
        SELECT * FROM km_entries AS k
        WHERE k.id = (
            SELECT k2.id FROM km_entries AS k2
            WHERE k2.carId = k.carId
            ORDER BY k2.date DESC, k2.id DESC
            LIMIT 1
        )
        ORDER BY k.carId ASC
        """,
    )
    fun observeLatestPerCar(): Flow<List<KmEntryEntity>>

    @Query("SELECT * FROM km_entries WHERE carId = :carId ORDER BY date DESC, id DESC LIMIT 1")
    fun observeLatestForCar(carId: Long): Flow<KmEntryEntity?>

    /** All entries of a car, newest first. */
    @Query("SELECT * FROM km_entries WHERE carId = :carId ORDER BY date DESC, id DESC")
    fun observeForCar(carId: Long): Flow<List<KmEntryEntity>>
}
