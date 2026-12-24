package com.hasancbngl.carreminderapp.app.di

import org.koin.core.context.startKoin
import org.koin.dsl.KoinAppDeclaration

/**
 * Starts Koin. Called exactly once per platform: from `CarReminderApplication` on Android and
 * from the `iOSApp` init on iOS (exported as `InitKoinKt.doInitKoin(config:)`).
 */
fun initKoin(config: KoinAppDeclaration? = null) {
    startKoin {
        config?.invoke(this)
        modules(
            // core and feature modules are added here as they are created
        )
    }
}
