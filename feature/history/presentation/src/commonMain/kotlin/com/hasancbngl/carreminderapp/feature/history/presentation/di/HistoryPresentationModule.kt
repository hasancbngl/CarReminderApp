package com.hasancbngl.carreminderapp.feature.history.presentation.di

import com.hasancbngl.carreminderapp.feature.history.presentation.HistoryViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val historyPresentationModule = module {
    viewModelOf(::HistoryViewModel)
}
