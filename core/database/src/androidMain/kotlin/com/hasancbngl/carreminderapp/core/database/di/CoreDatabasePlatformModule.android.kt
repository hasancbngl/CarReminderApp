package com.hasancbngl.carreminderapp.core.database.di

import com.hasancbngl.carreminderapp.core.database.databaseBuilder
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.Module
import org.koin.dsl.module

actual val coreDatabasePlatformModule: Module = module {
    single { databaseBuilder(androidContext()) }
}
