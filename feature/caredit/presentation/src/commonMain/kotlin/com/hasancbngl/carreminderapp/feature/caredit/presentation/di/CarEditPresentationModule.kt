package com.hasancbngl.carreminderapp.feature.caredit.presentation.di

import com.hasancbngl.carreminderapp.feature.caredit.presentation.CarEditViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val carEditPresentationModule = module {
    viewModelOf(::CarEditViewModel)
}
