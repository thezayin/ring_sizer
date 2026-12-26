package com.dynasty.ringsizer.features.onboarding.data.repository

import com.dynasty.ringsizer.core.datastore.domain.repository.PreferencesRepository
import com.dynasty.ringsizer.features.onboarding.domain.repository.OnboardingRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class OnboardingRepositoryImpl(
    private val preferencesRepository: PreferencesRepository
) : OnboardingRepository {

    override val hasSeenWelcome: Flow<Boolean> =
        preferencesRepository.settings.map { it.welcomeSeen }

    override suspend fun setWelcomeSeen(seen: Boolean) {
        preferencesRepository.setWelcomeSeen(seen)
    }
}