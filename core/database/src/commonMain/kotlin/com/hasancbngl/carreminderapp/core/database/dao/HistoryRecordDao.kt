package com.hasancbngl.carreminderapp.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.hasancbngl.carreminderapp.core.database.entity.HistoryRecordEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface HistoryRecordDao {
    @Insert
    suspend fun insert(record: HistoryRecordEntity): Long

    /** Returns the number of updated rows: 0 when the record does not exist. */
    @Update
    suspend fun update(record: HistoryRecordEntity): Int

    /** Returns the number of deleted rows. */
    @Query("DELETE FROM history_records WHERE id = :id")
    suspend fun deleteById(id: Long): Int

    /** All records of a car, newest first. */
    @Query("SELECT * FROM history_records WHERE carId = :carId ORDER BY date DESC, id DESC")
    fun observeForCar(carId: Long): Flow<List<HistoryRecordEntity>>
}
