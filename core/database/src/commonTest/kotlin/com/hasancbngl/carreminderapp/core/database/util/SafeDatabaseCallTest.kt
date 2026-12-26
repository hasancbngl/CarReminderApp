package com.hasancbngl.carreminderapp.core.database.util

import assertk.assertFailure
import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isInstanceOf
import com.hasancbngl.carreminderapp.core.database.datasource.requireRowChanged
import com.hasancbngl.carreminderapp.core.domain.util.DataError
import com.hasancbngl.carreminderapp.core.domain.util.Result
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.test.runTest
import kotlin.test.Test

class SafeDatabaseCallTest {

    @Test
    fun diskFullMessagesMapToDiskFull() {
        listOf(
            "Error code: 13, message: database or disk is full",
            "SQLITE_FULL",
            "[SQLITE_FULL] Insertion failed because database is full (DATABASE OR DISK IS FULL)",
        ).forEach { message ->
            assertThat(sqliteMessageToLocalError(message), name = message).isEqualTo(DataError.Local.DISK_FULL)
        }
    }

    @Test
    fun uniqueConstraintMessagesMapToAlreadyExists() {
        listOf(
            "Error code: 2067, message: UNIQUE constraint failed: cars.plate",
            "unique constraint failed: cars.plate",
        ).forEach { message ->
            assertThat(sqliteMessageToLocalError(message), name = message).isEqualTo(DataError.Local.ALREADY_EXISTS)
        }
    }

    @Test
    fun otherSqliteMessagesAndMissingMessagesMapToUnknown() {
        listOf(
            "FOREIGN KEY constraint failed",
            "",
            "full table scan",
            null,
        ).forEach { message ->
            assertThat(sqliteMessageToLocalError(message), name = "$message").isEqualTo(DataError.Local.UNKNOWN)
        }
    }

    @Test
    fun nonSqliteExceptionsMapToUnknownEvenWhenTheMessageSaysDiskIsFull() {
        assertThat(IllegalStateException("database or disk is full").toLocalError())
            .isEqualTo(DataError.Local.UNKNOWN)
    }

    @Test
    fun successfulCallIsWrappedInSuccess() = runTest {
        assertThat(safeDatabaseCall { 42L }).isEqualTo(Result.Success(42L))
    }

    @Test
    fun failingCallIsReturnedAsAnErrorInsteadOfThrown() = runTest {
        assertThat(safeDatabaseCall<Long> { throw IllegalStateException("boom") })
            .isEqualTo(Result.Error(DataError.Local.UNKNOWN))
    }

    @Test
    fun cancellationIsRethrownAndNotSwallowedAsAnError() = runTest {
        assertFailure { safeDatabaseCall<Long> { throw CancellationException("cancelled") } }
            .isInstanceOf<CancellationException>()
    }

    @Test
    fun zeroChangedRowsMeansNotFound() {
        assertThat(Result.Success(0).requireRowChanged()).isEqualTo(Result.Error(DataError.Local.NOT_FOUND))
    }

    @Test
    fun changedRowsMeanSuccessAndErrorsPassThrough() {
        assertThat(Result.Success(1).requireRowChanged()).isEqualTo(Result.Success(Unit))
        DataError.Local.entries.forEach { error ->
            assertThat(Result.Error(error).requireRowChanged(), name = "$error").isEqualTo(Result.Error(error))
        }
    }
}
