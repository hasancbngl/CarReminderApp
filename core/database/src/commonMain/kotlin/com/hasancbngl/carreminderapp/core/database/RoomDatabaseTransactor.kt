package com.hasancbngl.carreminderapp.core.database

import androidx.room.immediateTransaction
import androidx.room.useWriterConnection
import com.hasancbngl.carreminderapp.core.data.transaction.DatabaseTransactor
import com.hasancbngl.carreminderapp.core.domain.util.Error
import com.hasancbngl.carreminderapp.core.domain.util.Result

/** DAO calls made inside the block run on the transaction's connection. */
class RoomDatabaseTransactor(
    private val database: CarReminderDatabase,
) : DatabaseTransactor {

    override suspend fun <T, E : Error> inTransaction(
        block: suspend () -> Result<T, E>,
    ): Result<T, E> = database.useWriterConnection { transactor ->
        transactor.immediateTransaction {
            val result = block()
            if (result is Result.Error) rollback(result)
            result
        }
    }
}
