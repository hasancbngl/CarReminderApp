package com.hasancbngl.carreminderapp.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.hasancbngl.carreminderapp.core.database.entity.KmEntryEntity
import kotlinx.coroutines.flow.Flow

/** Lists are newest first: latest date, and on the same date the one saved last. */
@Dao
interface KmEntryDao {
    @Insert
    suspend fun insert(entry: KmEntryEntity): Long

    /** Inserts entries keeping their ids (used to restore a snapshot). */
    @Insert
    suspend fun insertAll(entries: List<KmEntryEntity>)

    /** Returns the number of updated rows: 0 when the entry does not exist. */
    @Update
    suspend fun update(entry: KmEntryEntity): Int

    @Query("DELETE FROM km_entries WHERE carId = :carId")
    suspend fun deleteForCar(carId: Long)

    @Query("SELECT * FROM km_entries ORDER BY carId ASC, date DESC, id DESC")
    fun observeAll(): Flow<List<KmEntryEntity>>

    @Query("SELECT * FROM km_entries WHERE carId = :carId ORDER BY date DESC, id DESC")
    fun observeForCar(carId: Long): Flow<List<KmEntryEntity>>

    @Query("SELECT * FROM km_entries WHERE carId = :carId ORDER BY date DESC, id DESC")
    suspend fun getForCar(carId: Long): List<KmEntryEntity>
}
