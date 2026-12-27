package com.hasancbngl.carreminderapp.app.di

import com.hasancbngl.carreminderapp.app.reminder.AlarmManagerReminderScheduler
import com.hasancbngl.carreminderapp.core.domain.reminder.ReminderScheduler
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.Module
import org.koin.dsl.module

actual val appPlatformModule: Module = module {
    single<ReminderScheduler> { AlarmManagerReminderScheduler(androidContext()) }
}

internal actual fun onKoinStarted() = Unit
