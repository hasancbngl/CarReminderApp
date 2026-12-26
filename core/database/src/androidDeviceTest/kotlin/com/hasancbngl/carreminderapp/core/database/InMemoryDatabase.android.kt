package com.hasancbngl.carreminderapp.core.database

import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.test.platform.app.InstrumentationRegistry

actual fun inMemoryDatabaseBuilder(): RoomDatabase.Builder<CarReminderDatabase> =
    Room.inMemoryDatabaseBuilder<CarReminderDatabase>(
        InstrumentationRegistry.getInstrumentation().targetContext,
    )
