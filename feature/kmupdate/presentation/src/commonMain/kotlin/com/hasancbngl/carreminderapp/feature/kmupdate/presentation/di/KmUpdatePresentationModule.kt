package com.hasancbngl.carreminderapp.feature.kmupdate.presentation.di

import com.hasancbngl.carreminderapp.feature.kmupdate.presentation.KmUpdateViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val kmUpdatePresentationModule = module {
    viewModelOf(::KmUpdateViewModel)
}
