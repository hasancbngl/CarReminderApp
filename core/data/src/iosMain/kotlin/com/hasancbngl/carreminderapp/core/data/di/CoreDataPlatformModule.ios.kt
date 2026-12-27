package com.hasancbngl.carreminderapp.core.data.di

import com.hasancbngl.carreminderapp.core.data.settings.SETTINGS_FILE_NAME
import com.hasancbngl.carreminderapp.core.data.settings.createSettingsDataStore
import kotlinx.cinterop.ExperimentalForeignApi
import org.koin.core.module.Module
import org.koin.dsl.module
import platform.Foundation.NSDocumentDirectory
import platform.Foundation.NSFileManager
import platform.Foundation.NSUserDomainMask

actual val coreDataPlatformModule: Module = module {
    single { createSettingsDataStore { documentDirectory() + "/$SETTINGS_FILE_NAME" } }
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
