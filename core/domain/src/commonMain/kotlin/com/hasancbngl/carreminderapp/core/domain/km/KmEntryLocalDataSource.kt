package com.hasancbngl.carreminderapp.core.domain.km

import com.hasancbngl.carreminderapp.core.domain.util.DataError
import com.hasancbngl.carreminderapp.core.domain.util.EmptyResult
import com.hasancbngl.carreminderapp.core.domain.util.Result
import kotlinx.coroutines.flow.Flow

/**
 * On-device storage of km entries. Lists are newest first: latest date, and on the same date the
 * one saved last.
 */
interface KmEntryLocalDataSource {
    /** The entries of every car, newest first. */
    fun observeAllEntries(): Flow<List<KmEntry>>

    /** The entries of [carId], newest first. */
    fun observeEntries(carId: Long): Flow<List<KmEntry>>

    /** The entries of [carId], newest first. */
    suspend fun getEntries(carId: Long): Result<List<KmEntry>, DataError.Local>

    /** Inserts a new entry (its [KmEntry.id] is ignored) and returns the generated id. */
    suspend fun insertEntry(entry: KmEntry): Result<Long, DataError.Local>

    /** Updates an existing entry. [DataError.Local.NOT_FOUND] when it does not exist. */
    suspend fun updateEntry(entry: KmEntry): EmptyResult<DataError.Local>

    /** Replaces all entries of [carId] with [entries], keeping their ids. Used to undo a change. */
    suspend fun replaceEntries(carId: Long, entries: List<KmEntry>): EmptyResult<DataError.Local>
}
