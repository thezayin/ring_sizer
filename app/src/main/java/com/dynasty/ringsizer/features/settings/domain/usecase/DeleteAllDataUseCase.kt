package com.dynasty.ringsizer.features.settings.domain.usecase

import com.dynasty.ringsizer.features.settings.domain.repository.SettingsRepository

class DeleteAllDataUseCase(
    private val repository: SettingsRepository
) {
    suspend operator fun invoke() = repository.deleteAllData()
}