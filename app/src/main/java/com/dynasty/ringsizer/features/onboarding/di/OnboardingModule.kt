package com.dynasty.ringsizer.features.onboarding.di

import com.dynasty.ringsizer.features.onboarding.data.repository.OnboardingRepositoryImpl
import com.dynasty.ringsizer.features.onboarding.domain.repository.OnboardingRepository
import com.dynasty.ringsizer.features.onboarding.domain.usecase.CompleteWelcomeUseCase
import com.dynasty.ringsizer.features.onboarding.domain.usecase.HasSeenWelcomeUseCase
import com.dynasty.ringsizer.features.onboarding.presentation.WelcomeViewModel
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.bind
import org.koin.dsl.module

val onboardingModule = module {
    singleOf(::OnboardingRepositoryImpl) bind OnboardingRepository::class
    factoryOf(::HasSeenWelcomeUseCase)
    factoryOf(::CompleteWelcomeUseCase)
    viewModelOf(::WelcomeViewModel)
}