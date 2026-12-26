package com.hasancbngl.carreminderapp.core.database.util

import androidx.sqlite.SQLiteException
import co.touchlab.kermit.Logger
import com.hasancbngl.carreminderapp.core.domain.util.DataError
import com.hasancbngl.carreminderapp.core.domain.util.Result
import kotlin.coroutines.cancellation.CancellationException

/** Runs a database call and turns any failure into a [DataError.Local]. Cancellation is rethrown. */
internal suspend inline fun <T> safeDatabaseCall(crossinline call: suspend () -> T): Result<T, DataError.Local> {
    return try {
        Result.Success(call())
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Logger.e(e) { "Database call failed" }
        Result.Error(e.toLocalError())
    }
}

internal fun Throwable.toLocalError(): DataError.Local =
    if (this is SQLiteException) sqliteMessageToLocalError(message) else DataError.Local.UNKNOWN

/** SQLite reports a full disk as result code SQLITE_FULL (13), "database or disk is full". */
internal fun sqliteMessageToLocalError(message: String?): DataError.Local {
    val text = message.orEmpty()
    val isDiskFull = text.contains("SQLITE_FULL") || text.contains("disk is full", ignoreCase = true)
    return if (isDiskFull) DataError.Local.DISK_FULL else DataError.Local.UNKNOWN
}
