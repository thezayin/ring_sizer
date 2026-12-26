package com.dynasty.ringsizer.features.settings.domain.usecase

import com.dynasty.ringsizer.features.settings.domain.repository.SettingsRepository

class GetSavedSizeCountUseCase(
    private val repository: SettingsRepository
) {
    suspend operator fun invoke(): Int = repository.getSavedSizeCount()
}