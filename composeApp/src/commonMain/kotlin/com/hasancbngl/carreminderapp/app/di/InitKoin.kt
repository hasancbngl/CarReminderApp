package com.hasancbngl.carreminderapp.app.di

import com.hasancbngl.carreminderapp.core.data.di.coreDataModule
import com.hasancbngl.carreminderapp.core.database.di.coreDatabaseModule
import com.hasancbngl.carreminderapp.feature.carlist.presentation.di.carListPresentationModule
import com.hasancbngl.carreminderapp.feature.caredit.presentation.di.carEditPresentationModule
import com.hasancbngl.carreminderapp.feature.cardetail.presentation.di.carDetailPresentationModule
import com.hasancbngl.carreminderapp.feature.history.presentation.di.historyPresentationModule
import com.hasancbngl.carreminderapp.feature.kmupdate.presentation.di.kmUpdatePresentationModule
import com.hasancbngl.carreminderapp.feature.settings.presentation.di.settingsPresentationModule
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
            // core
            coreDatabaseModule,
            coreDataModule,
            appModule,
            // features
            carListPresentationModule,
            carEditPresentationModule,
            carDetailPresentationModule,
            historyPresentationModule,
            kmUpdatePresentationModule,
            settingsPresentationModule,
        )
    }
}
