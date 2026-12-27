package com.hasancbngl.carreminderapp.feature.carlist.presentation.di

import com.hasancbngl.carreminderapp.feature.carlist.presentation.CarListViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val carListPresentationModule = module {
    viewModelOf(::CarListViewModel)
}
