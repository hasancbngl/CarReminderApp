package com.hasancbngl.carreminderapp.core.database.di

import com.hasancbngl.carreminderapp.core.data.transaction.DatabaseTransactor
import com.hasancbngl.carreminderapp.core.database.CarReminderDatabase
import com.hasancbngl.carreminderapp.core.database.RoomDatabaseTransactor
import com.hasancbngl.carreminderapp.core.database.createCarReminderDatabase
import com.hasancbngl.carreminderapp.core.database.datasource.RoomCarDataSource
import com.hasancbngl.carreminderapp.core.database.datasource.RoomHistoryRecordDataSource
import com.hasancbngl.carreminderapp.core.database.datasource.RoomKmEntryDataSource
import com.hasancbngl.carreminderapp.core.domain.car.CarLocalDataSource
import com.hasancbngl.carreminderapp.core.domain.history.HistoryRecordLocalDataSource
import com.hasancbngl.carreminderapp.core.domain.km.KmEntryLocalDataSource
import org.koin.core.module.Module
import org.koin.core.module.dsl.bind
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module

/** Provides the platform `RoomDatabase.Builder<CarReminderDatabase>`. */
expect val coreDatabasePlatformModule: Module

val coreDatabaseModule = module {
    includes(coreDatabasePlatformModule)

    single { createCarReminderDatabase(get()) }
    single { get<CarReminderDatabase>().carDao() }
    single { get<CarReminderDatabase>().kmEntryDao() }
    single { get<CarReminderDatabase>().historyRecordDao() }

    singleOf(::RoomCarDataSource) { bind<CarLocalDataSource>() }
    singleOf(::RoomKmEntryDataSource) { bind<KmEntryLocalDataSource>() }
    singleOf(::RoomHistoryRecordDataSource) { bind<HistoryRecordLocalDataSource>() }
    singleOf(::RoomDatabaseTransactor) { bind<DatabaseTransactor>() }
}
