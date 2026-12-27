package com.hasancbngl.carreminderapp.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.hasancbngl.carreminderapp.core.database.entity.CarEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CarDao {
    @Insert
    suspend fun insert(car: CarEntity): Long

    /** Returns the number of updated rows: 0 when the car does not exist. */
    @Update
    suspend fun update(car: CarEntity): Int

    /** Returns the number of deleted rows. Km entries and history are removed by cascade. */
    @Query("DELETE FROM cars WHERE id = :id")
    suspend fun deleteById(id: Long): Int

    @Query("SELECT * FROM cars ORDER BY id ASC")
    fun observeAll(): Flow<List<CarEntity>>

    @Query("SELECT * FROM cars WHERE id = :id")
    fun observeById(id: Long): Flow<CarEntity?>

    @Query("SELECT * FROM cars WHERE id = :id")
    suspend fun getById(id: Long): CarEntity?
}
