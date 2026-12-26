package com.hasancbngl.carreminderapp.core.domain.km

import com.hasancbngl.carreminderapp.core.domain.util.DataError
import com.hasancbngl.carreminderapp.core.domain.util.Result
import kotlinx.coroutines.flow.Flow

/** On-device storage of km entries. */
interface KmEntryLocalDataSource {
    /**
     * The newest entry of every car that has one. Newest means latest date; entries on the
     * same date are ordered by insertion, so the one saved last wins.
     */
    fun observeLatestEntries(): Flow<List<KmEntry>>

    /** The newest entry of [carId], or `null` when it has none. */
    fun observeLatestEntry(carId: Long): Flow<KmEntry?>

    /** Inserts a new entry (its [KmEntry.id] is ignored) and returns the generated id. */
    suspend fun insertEntry(entry: KmEntry): Result<Long, DataError.Local>
}
