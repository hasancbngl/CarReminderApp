package com.hasancbngl.carreminderapp.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.hasancbngl.carreminderapp.core.database.entity.HistoryRecordEntity
import kotlinx.coroutines.flow.Flow

/** Lists are newest first: latest date, and on the same date the one saved last. */
@Dao
interface HistoryRecordDao {
    @Insert
    suspend fun insert(record: HistoryRecordEntity): Long

    /** Inserts records keeping their ids (used to restore a snapshot). */
    @Insert
    suspend fun insertAll(records: List<HistoryRecordEntity>)

    /** Returns the number of updated rows: 0 when the record does not exist. */
    @Update
    suspend fun update(record: HistoryRecordEntity): Int

    /** Returns the number of deleted rows. */
    @Query("DELETE FROM history_records WHERE id = :id")
    suspend fun deleteById(id: Long): Int

    @Query("DELETE FROM history_records WHERE carId = :carId")
    suspend fun deleteForCar(carId: Long)

    @Query("SELECT * FROM history_records WHERE carId = :carId ORDER BY date DESC, id DESC")
    fun observeForCar(carId: Long): Flow<List<HistoryRecordEntity>>

    @Query("SELECT * FROM history_records WHERE carId = :carId ORDER BY date DESC, id DESC")
    suspend fun getForCar(carId: Long): List<HistoryRecordEntity>
}
