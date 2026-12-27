package com.hasancbngl.carreminderapp.core.database.datasource

import com.hasancbngl.carreminderapp.core.database.dao.KmEntryDao
import com.hasancbngl.carreminderapp.core.database.mappers.toKmEntry
import com.hasancbngl.carreminderapp.core.database.mappers.toKmEntryEntity
import com.hasancbngl.carreminderapp.core.database.util.safeDatabaseCall
import com.hasancbngl.carreminderapp.core.domain.km.KmEntry
import com.hasancbngl.carreminderapp.core.domain.km.KmEntryLocalDataSource
import com.hasancbngl.carreminderapp.core.domain.util.DataError
import com.hasancbngl.carreminderapp.core.domain.util.EmptyResult
import com.hasancbngl.carreminderapp.core.domain.util.Result
import com.hasancbngl.carreminderapp.core.domain.util.map
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RoomKmEntryDataSource(
    private val kmEntryDao: KmEntryDao,
) : KmEntryLocalDataSource {

    override fun observeAllEntries(): Flow<List<KmEntry>> =
        kmEntryDao.observeAll().map { entries -> entries.map { it.toKmEntry() } }

    override fun observeEntries(carId: Long): Flow<List<KmEntry>> =
        kmEntryDao.observeForCar(carId).map { entries -> entries.map { it.toKmEntry() } }

    override suspend fun getEntries(carId: Long): Result<List<KmEntry>, DataError.Local> =
        safeDatabaseCall { kmEntryDao.getForCar(carId) }.map { entries -> entries.map { it.toKmEntry() } }

    override suspend fun insertEntry(entry: KmEntry): Result<Long, DataError.Local> =
        safeDatabaseCall { kmEntryDao.insert(entry.copy(id = 0).toKmEntryEntity()) }

    override suspend fun updateEntry(entry: KmEntry): EmptyResult<DataError.Local> =
        safeDatabaseCall { kmEntryDao.update(entry.toKmEntryEntity()) }.requireRowChanged()

    override suspend fun replaceEntries(carId: Long, entries: List<KmEntry>): EmptyResult<DataError.Local> =
        safeDatabaseCall {
            kmEntryDao.deleteForCar(carId)
            kmEntryDao.insertAll(entries.map { it.copy(carId = carId).toKmEntryEntity() })
        }
}
