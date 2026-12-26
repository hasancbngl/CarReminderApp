package com.hasancbngl.carreminderapp.core.database.datasource

import com.hasancbngl.carreminderapp.core.database.dao.KmEntryDao
import com.hasancbngl.carreminderapp.core.database.mappers.toKmEntry
import com.hasancbngl.carreminderapp.core.database.mappers.toKmEntryEntity
import com.hasancbngl.carreminderapp.core.database.util.safeDatabaseCall
import com.hasancbngl.carreminderapp.core.domain.km.KmEntry
import com.hasancbngl.carreminderapp.core.domain.km.KmEntryLocalDataSource
import com.hasancbngl.carreminderapp.core.domain.util.DataError
import com.hasancbngl.carreminderapp.core.domain.util.Result
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RoomKmEntryDataSource(
    private val kmEntryDao: KmEntryDao,
) : KmEntryLocalDataSource {

    override fun observeLatestEntries(): Flow<List<KmEntry>> =
        kmEntryDao.observeLatestPerCar().map { entries -> entries.map { it.toKmEntry() } }

    override fun observeLatestEntry(carId: Long): Flow<KmEntry?> =
        kmEntryDao.observeLatestForCar(carId).map { it?.toKmEntry() }

    override suspend fun insertEntry(entry: KmEntry): Result<Long, DataError.Local> =
        safeDatabaseCall { kmEntryDao.insert(entry.copy(id = 0).toKmEntryEntity()) }
}
