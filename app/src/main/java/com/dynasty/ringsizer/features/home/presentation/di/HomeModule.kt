package com.dynasty.ringsizer.features.home.presentation.di

import com.dynasty.ringsizer.features.home.data.repository.HomeRepositoryImpl
import com.dynasty.ringsizer.features.home.domain.repository.HomeRepository
import com.dynasty.ringsizer.features.home.domain.usecase.ObserveHomeSnapshotUseCase
import com.dynasty.ringsizer.features.home.presentation.HomeViewModel
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.bind
import org.koin.dsl.module

val homeModule = module {
    singleOf(::HomeRepositoryImpl) bind HomeRepository::class
    factoryOf(::ObserveHomeSnapshotUseCase)
    viewModelOf(::HomeViewModel)
}