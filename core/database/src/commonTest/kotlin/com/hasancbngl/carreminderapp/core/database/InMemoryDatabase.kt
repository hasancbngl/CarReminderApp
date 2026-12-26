package com.hasancbngl.carreminderapp.core.database

import androidx.room.RoomDatabase

/**
 * In-memory builder for `*IntegrationTest`s. Real SQLite needs a device or simulator on Android,
 * so the host JVM actual throws; those tests are filtered off the host JVM by the convention plugin.
 */
expect fun inMemoryDatabaseBuilder(): RoomDatabase.Builder<CarReminderDatabase>

fun createInMemoryDatabase(): CarReminderDatabase = createCarReminderDatabase(inMemoryDatabaseBuilder())
