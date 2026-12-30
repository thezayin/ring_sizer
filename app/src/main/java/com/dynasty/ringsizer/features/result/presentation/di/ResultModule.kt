package com.dynasty.ringsizer.features.result.presentation.di

import com.dynasty.ringsizer.features.result.data.repository.ResultRepositoryImpl
import com.dynasty.ringsizer.features.result.domain.repository.ResultRepository
import com.dynasty.ringsizer.features.result.domain.usecase.CreatePersonUseCase
import com.dynasty.ringsizer.features.result.domain.usecase.FindExistingSizeUseCase
import com.dynasty.ringsizer.features.result.domain.usecase.GetLastResultTabUseCase
import com.dynasty.ringsizer.features.result.domain.usecase.GetPeopleUseCase
import com.dynasty.ringsizer.features.result.domain.usecase.SaveSizeUseCase
import com.dynasty.ringsizer.features.result.domain.usecase.SetLastResultTabUseCase
import com.dynasty.ringsizer.features.result.presentation.ResultViewModel
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.bind
import org.koin.dsl.module

val resultModule = module {
    singleOf(::ResultRepositoryImpl) bind ResultRepository::class
    factoryOf(::SaveSizeUseCase)
    factoryOf(::FindExistingSizeUseCase)
    factoryOf(::GetPeopleUseCase)
    factoryOf(::CreatePersonUseCase)
    factoryOf(::GetLastResultTabUseCase)
    factoryOf(::SetLastResultTabUseCase)
    viewModelOf(::ResultViewModel)
}