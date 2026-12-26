package com.dynasty.ringsizer.features.onboarding.domain.usecase

import com.dynasty.ringsizer.features.onboarding.domain.repository.OnboardingRepository

class CompleteWelcomeUseCase(
    private val repository: OnboardingRepository
) {
    suspend operator fun invoke() {
        repository.setWelcomeSeen(true)
    }
}