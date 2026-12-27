package com.hasancbngl.carreminderapp.feature.cardetail.presentation.di

import com.hasancbngl.carreminderapp.feature.cardetail.presentation.CarDetailViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val carDetailPresentationModule = module {
    viewModelOf(::CarDetailViewModel)
}
