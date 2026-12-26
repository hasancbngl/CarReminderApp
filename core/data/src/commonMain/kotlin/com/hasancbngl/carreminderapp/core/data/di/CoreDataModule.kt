package com.hasancbngl.carreminderapp.core.data.di

import com.hasancbngl.carreminderapp.core.data.car.LocalCarRepository
import com.hasancbngl.carreminderapp.core.domain.car.CarRepository
import org.koin.core.module.dsl.bind
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module

val coreDataModule = module {
    singleOf(::LocalCarRepository) { bind<CarRepository>() }
}
