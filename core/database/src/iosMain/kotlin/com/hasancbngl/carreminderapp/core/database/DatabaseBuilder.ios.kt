package com.hasancbngl.carreminderapp.core.database

import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.cinterop.ExperimentalForeignApi
import platform.Foundation.NSDocumentDirectory
import platform.Foundation.NSFileManager
import platform.Foundation.NSUserDomainMask

fun databaseBuilder(): RoomDatabase.Builder<CarReminderDatabase> {
    return Room.databaseBuilder<CarReminderDatabase>(name = documentDirectory() + "/$DATABASE_FILE_NAME")
}

@OptIn(ExperimentalForeignApi::class)
private fun documentDirectory(): String {
    val directory = NSFileManager.defaultManager.URLForDirectory(
        directory = NSDocumentDirectory,
        inDomain = NSUserDomainMask,
        appropriateForURL = null,
        create = false,
        error = null,
    )
    return requireNotNull(directory?.path) { "Documents directory is not available" }
}
