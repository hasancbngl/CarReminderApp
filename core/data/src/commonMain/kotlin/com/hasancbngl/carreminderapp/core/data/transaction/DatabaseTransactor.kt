package com.hasancbngl.carreminderapp.core.data.transaction

import com.hasancbngl.carreminderapp.core.domain.util.Error
import com.hasancbngl.carreminderapp.core.domain.util.Result

/** Runs several data source writes atomically. */
interface DatabaseTransactor {
    /**
     * Runs [block] in one write transaction. The transaction is committed when [block] returns
     * [Result.Success] and rolled back when it returns [Result.Error] or throws (the exception is
     * rethrown).
     */
    suspend fun <T, E : Error> inTransaction(block: suspend () -> Result<T, E>): Result<T, E>
}
