package com.hasancbngl.carreminderapp

import android.app.Application
import com.hasancbngl.carreminderapp.app.di.initKoin
import org.koin.android.ext.koin.androidContext

class CarReminderApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        initKoin {
            androidContext(this@CarReminderApplication)
        }
    }
}
