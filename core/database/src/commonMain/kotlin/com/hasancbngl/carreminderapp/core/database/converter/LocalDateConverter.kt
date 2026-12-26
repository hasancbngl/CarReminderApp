package com.hasancbngl.carreminderapp.core.database.converter

import androidx.room.TypeConverter
import kotlinx.datetime.LocalDate

/** Stores [LocalDate] as days since 1970-01-01, so dates sort correctly in SQL. */
object LocalDateConverter {
    @TypeConverter
    fun toEpochDays(date: LocalDate): Long = date.toEpochDays()

    @TypeConverter
    fun fromEpochDays(epochDays: Long): LocalDate = LocalDate.fromEpochDays(epochDays)
}
