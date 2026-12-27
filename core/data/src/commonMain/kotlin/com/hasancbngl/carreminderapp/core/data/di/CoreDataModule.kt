package com.hasancbngl.carreminderapp.core.data.di

import com.hasancbngl.carreminderapp.core.data.car.LocalCarRepository
import com.hasancbngl.carreminderapp.core.data.reminder.DataStoreReminderStateDataSource
import com.hasancbngl.carreminderapp.core.data.settings.DataStoreSettingsDataSource
import com.hasancbngl.carreminderapp.core.domain.car.CarRepository
import com.hasancbngl.carreminderapp.core.domain.reminder.ReminderStateLocalDataSource
import com.hasancbngl.carreminderapp.core.domain.settings.SettingsLocalDataSource
import org.koin.core.module.Module
import org.koin.core.module.dsl.bind
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module

/** Provides the settings `DataStore<Preferences>` (the file path is platform specific). */
expect val coreDataPlatformModule: Module

val coreDataModule = module {
    includes(coreDataPlatformModule)

    singleOf(::LocalCarRepository) { bind<CarRepository>() }
    singleOf(::DataStoreSettingsDataSource) { bind<SettingsLocalDataSource>() }
    singleOf(::DataStoreReminderStateDataSource) { bind<ReminderStateLocalDataSource>() }
}
