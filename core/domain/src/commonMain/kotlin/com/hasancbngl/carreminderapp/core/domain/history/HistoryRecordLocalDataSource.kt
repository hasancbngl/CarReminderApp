package com.hasancbngl.carreminderapp.core.domain.history

import com.hasancbngl.carreminderapp.core.domain.util.DataError
import com.hasancbngl.carreminderapp.core.domain.util.EmptyResult
import com.hasancbngl.carreminderapp.core.domain.util.Result
import kotlinx.coroutines.flow.Flow

/** On-device storage of history records. Lists are newest first (date, then the one saved last). */
interface HistoryRecordLocalDataSource {
    fun observeRecords(carId: Long): Flow<List<HistoryRecord>>

    suspend fun getRecords(carId: Long): Result<List<HistoryRecord>, DataError.Local>

    /** Inserts a new record (its [HistoryRecord.id] is ignored) and returns the generated id. */
    suspend fun insertRecord(record: HistoryRecord): Result<Long, DataError.Local>

    /** [DataError.Local.NOT_FOUND] when the record does not exist. */
    suspend fun updateRecord(record: HistoryRecord): EmptyResult<DataError.Local>

    /** [DataError.Local.NOT_FOUND] when the record does not exist. */
    suspend fun deleteRecord(id: Long): EmptyResult<DataError.Local>

    /** Replaces all records of [carId] with [records], keeping their ids. Used to undo a change. */
    suspend fun replaceRecords(carId: Long, records: List<HistoryRecord>): EmptyResult<DataError.Local>
}
