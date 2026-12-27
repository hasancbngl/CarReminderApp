package com.hasancbngl.carreminderapp.core.data.di

import com.hasancbngl.carreminderapp.core.data.settings.SETTINGS_FILE_NAME
import com.hasancbngl.carreminderapp.core.data.settings.createSettingsDataStore
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.Module
import org.koin.dsl.module

actual val coreDataPlatformModule: Module = module {
    single {
        val context = androidContext()
        createSettingsDataStore { context.filesDir.resolve(SETTINGS_FILE_NAME).absolutePath }
    }
}
