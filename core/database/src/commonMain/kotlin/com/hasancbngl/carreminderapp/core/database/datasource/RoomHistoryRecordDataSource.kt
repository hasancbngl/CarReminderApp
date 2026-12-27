package com.hasancbngl.carreminderapp.core.database.datasource

import com.hasancbngl.carreminderapp.core.database.dao.HistoryRecordDao
import com.hasancbngl.carreminderapp.core.database.mappers.toHistoryRecord
import com.hasancbngl.carreminderapp.core.database.mappers.toHistoryRecordEntity
import com.hasancbngl.carreminderapp.core.database.util.safeDatabaseCall
import com.hasancbngl.carreminderapp.core.domain.history.HistoryRecord
import com.hasancbngl.carreminderapp.core.domain.history.HistoryRecordLocalDataSource
import com.hasancbngl.carreminderapp.core.domain.util.DataError
import com.hasancbngl.carreminderapp.core.domain.util.EmptyResult
import com.hasancbngl.carreminderapp.core.domain.util.Result
import com.hasancbngl.carreminderapp.core.domain.util.map
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RoomHistoryRecordDataSource(
    private val historyRecordDao: HistoryRecordDao,
) : HistoryRecordLocalDataSource {

    override fun observeRecords(carId: Long): Flow<List<HistoryRecord>> =
        historyRecordDao.observeForCar(carId).map { records -> records.map { it.toHistoryRecord() } }

    override suspend fun getRecords(carId: Long): Result<List<HistoryRecord>, DataError.Local> =
        safeDatabaseCall { historyRecordDao.getForCar(carId) }
            .map { records -> records.map { it.toHistoryRecord() } }

    override suspend fun insertRecord(record: HistoryRecord): Result<Long, DataError.Local> =
        safeDatabaseCall { historyRecordDao.insert(record.copy(id = 0).toHistoryRecordEntity()) }

    override suspend fun updateRecord(record: HistoryRecord): EmptyResult<DataError.Local> =
        safeDatabaseCall { historyRecordDao.update(record.toHistoryRecordEntity()) }.requireRowChanged()

    override suspend fun deleteRecord(id: Long): EmptyResult<DataError.Local> =
        safeDatabaseCall { historyRecordDao.deleteById(id) }.requireRowChanged()

    override suspend fun replaceRecords(
        carId: Long,
        records: List<HistoryRecord>,
    ): EmptyResult<DataError.Local> = safeDatabaseCall {
        historyRecordDao.deleteForCar(carId)
        historyRecordDao.insertAll(records.map { it.copy(carId = carId).toHistoryRecordEntity() })
    }
}
