package com.hasancbngl.carreminderapp.app.di

import com.hasancbngl.carreminderapp.app.AppViewModel
import com.hasancbngl.carreminderapp.core.presentation.snackbar.SnackbarController
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.datetime.TimeZone
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module
import kotlin.time.Clock

/** App-wide singletons: clock, time zone, the app coroutine scope and the snackbar queue. */
val appModule = module {
    single<Clock> { Clock.System }
    factory { TimeZone.currentSystemDefault() }
    single { CoroutineScope(SupervisorJob() + Dispatchers.Default) }
    singleOf(::SnackbarController)
    viewModelOf(::AppViewModel)
}
