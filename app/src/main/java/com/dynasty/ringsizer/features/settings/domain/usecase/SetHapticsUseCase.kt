package com.dynasty.ringsizer.features.settings.domain.usecase

import com.dynasty.ringsizer.features.settings.domain.repository.SettingsRepository

class SetHapticsUseCase(
    private val repository: SettingsRepository
) {
    suspend operator fun invoke(enabled: Boolean) = repository.setHapticsEnabled(enabled)
}