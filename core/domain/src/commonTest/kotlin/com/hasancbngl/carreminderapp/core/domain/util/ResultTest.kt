package com.hasancbngl.carreminderapp.core.domain.util

import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import assertk.assertions.isSameInstanceAs
import kotlin.test.Test

class ResultTest {

    private val success: Result<Int, DataError.Local> = Result.Success(2)
    private val failure: Result<Int, DataError.Local> = Result.Error(DataError.Local.DISK_FULL)

    @Test
    fun `map transforms the data of a success`() {
        assertThat(success.map { it * 10 }).isEqualTo(Result.Success(20))
    }

    @Test
    fun `map keeps the error and never calls the transform`() {
        val calls = mutableListOf<Int>()

        val mapped = failure.map { calls += it; it * 10 }

        assertThat(mapped).isEqualTo(Result.Error(DataError.Local.DISK_FULL))
        assertThat(calls).isEmpty()
    }

    @Test
    fun `map can change the data type`() {
        val mapped: Result<String, DataError.Local> = success.map { "km $it" }

        assertThat(mapped).isEqualTo(Result.Success("km 2"))
    }

    @Test
    fun `onSuccess runs only for a success and returns the same instance`() {
        val seen = mutableListOf<Int>()

        val returned = success.onSuccess { seen += it }
        failure.onSuccess { seen += it }

        assertThat(seen).containsExactly(2)
        assertThat(returned).isSameInstanceAs(success)
    }

    @Test
    fun `onFailure runs only for an error and returns the same instance`() {
        val seen = mutableListOf<DataError.Local>()

        val returned = failure.onFailure { seen += it }
        success.onFailure { seen += it }

        assertThat(seen).containsExactly(DataError.Local.DISK_FULL)
        assertThat(returned).isSameInstanceAs(failure)
    }

    @Test
    fun `chained onSuccess and onFailure call exactly one branch`() {
        val calls = mutableListOf<String>()

        failure
            .onSuccess { calls += "success" }
            .onFailure { calls += "failure:$it" }

        assertThat(calls).containsExactly("failure:DISK_FULL")
    }

    @Test
    fun `asEmptyResult turns a success into Unit`() {
        assertThat(success.asEmptyResult()).isEqualTo(Result.Success(Unit))
    }

    @Test
    fun `asEmptyResult keeps the error`() {
        assertThat(failure.asEmptyResult()).isEqualTo(Result.Error(DataError.Local.DISK_FULL))
    }
}
