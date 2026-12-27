package com.hasancbngl.carreminderapp.app.di

import com.hasancbngl.carreminderapp.app.reminder.IosNotifications
import com.hasancbngl.carreminderapp.app.reminder.NotificationCenterReminderScheduler
import com.hasancbngl.carreminderapp.core.domain.reminder.ReminderScheduler
import kotlinx.datetime.TimeZone
import org.koin.core.module.Module
import org.koin.dsl.module

actual val appPlatformModule: Module = module {
    single<ReminderScheduler> { NotificationCenterReminderScheduler { TimeZone.currentSystemDefault() } }
}

/** Taps on notifications must find the delegate even when they launch the app. */
internal actual fun onKoinStarted() = IosNotifications.install()
