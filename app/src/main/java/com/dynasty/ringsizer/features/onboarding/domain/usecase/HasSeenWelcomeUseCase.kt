package com.dynasty.ringsizer.features.onboarding.domain.usecase

import com.dynasty.ringsizer.features.onboarding.domain.repository.OnboardingRepository
import kotlinx.coroutines.flow.Flow

class HasSeenWelcomeUseCase(
    private val repository: OnboardingRepository
) {
    operator fun invoke(): Flow<Boolean> = repository.hasSeenWelcome
}