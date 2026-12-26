package com.hasancbngl.carreminderapp.core.domain.util

/**
 * Errors from data sources. The app is local-only, so there is no network branch.
 */
sealed interface DataError : Error {
    enum class Local : DataError {
        DISK_FULL,
        NOT_FOUND,

        /** A unique value (a car's plate) is already used by another row. */
        ALREADY_EXISTS,
        UNKNOWN,
    }
}
