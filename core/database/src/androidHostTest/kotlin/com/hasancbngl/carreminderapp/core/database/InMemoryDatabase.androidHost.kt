package com.hasancbngl.carreminderapp.core.database

import androidx.room.RoomDatabase

actual fun inMemoryDatabaseBuilder(): RoomDatabase.Builder<CarReminderDatabase> =
    error("Room integration tests run on a device or the iOS simulator, not on the host JVM")
