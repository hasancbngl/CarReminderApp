package com.hasancbngl.carreminderapp.core.database

import androidx.room.Room
import androidx.room.RoomDatabase

actual fun inMemoryDatabaseBuilder(): RoomDatabase.Builder<CarReminderDatabase> =
    Room.inMemoryDatabaseBuilder<CarReminderDatabase>()
