package com.hasancbngl.carreminderapp.core.database

import androidx.room.ConstructedBy
import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.RoomDatabaseConstructor
import androidx.room.TypeConverters
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import com.hasancbngl.carreminderapp.core.database.converter.LocalDateConverter
import com.hasancbngl.carreminderapp.core.database.dao.CarDao
import com.hasancbngl.carreminderapp.core.database.dao.HistoryRecordDao
import com.hasancbngl.carreminderapp.core.database.dao.KmEntryDao
import com.hasancbngl.carreminderapp.core.database.entity.CarEntity
import com.hasancbngl.carreminderapp.core.database.entity.HistoryRecordEntity
import com.hasancbngl.carreminderapp.core.database.entity.KmEntryEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO

internal const val DATABASE_FILE_NAME = "car_reminder.db"

@Database(
    entities = [CarEntity::class, KmEntryEntity::class, HistoryRecordEntity::class],
    version = 1,
)
@TypeConverters(LocalDateConverter::class)
@ConstructedBy(CarReminderDatabaseConstructor::class)
abstract class CarReminderDatabase : RoomDatabase() {
    abstract fun carDao(): CarDao
    abstract fun kmEntryDao(): KmEntryDao
    abstract fun historyRecordDao(): HistoryRecordDao
}

// Room's KSP processor generates the actual implementations.
@Suppress("NO_ACTUAL_FOR_EXPECT", "KotlinNoActualForExpect")
expect object CarReminderDatabaseConstructor : RoomDatabaseConstructor<CarReminderDatabase> {
    override fun initialize(): CarReminderDatabase
}

/** Builds the database from a platform builder (file-backed in the app, in-memory in tests). */
fun createCarReminderDatabase(
    builder: RoomDatabase.Builder<CarReminderDatabase>,
): CarReminderDatabase = builder
    .setDriver(BundledSQLiteDriver())
    .setQueryCoroutineContext(Dispatchers.IO)
    .build()
