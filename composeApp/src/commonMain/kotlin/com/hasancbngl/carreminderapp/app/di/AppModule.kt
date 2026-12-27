package com.hasancbngl.carreminderapp.app.di

import com.hasancbngl.carreminderapp.app.AppViewModel
import com.hasancbngl.carreminderapp.app.reminder.ReminderSync
import com.hasancbngl.carreminderapp.core.presentation.snackbar.SnackbarController
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.datetime.TimeZone
import org.koin.core.module.Module
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module
import kotlin.time.Clock

/** Provides the platform `ReminderScheduler`. */
expect val appPlatformModule: Module

/** Runs platform setup that needs Koin (iOS: the notification delegate). */
internal expect fun onKoinStarted()

/** App-wide singletons: clock, time zone, the app scope, the snackbar queue and reminders. */
val appModule = module {
    includes(appPlatformModule)
    single<Clock> { Clock.System }
    factory { TimeZone.currentSystemDefault() }
    single { CoroutineScope(SupervisorJob() + Dispatchers.Default) }
    singleOf(::SnackbarController)
    viewModelOf(::AppViewModel)
    single {
        ReminderSync(
            carRepository = get(),
            settings = get(),
            reminderState = get(),
            scheduler = get(),
            clock = get(),
            timeZone = { TimeZone.currentSystemDefault() },
            appScope = get(),
        )
    }
}
