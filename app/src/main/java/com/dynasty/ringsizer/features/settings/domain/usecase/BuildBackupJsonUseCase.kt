package com.dynasty.ringsizer.features.settings.domain.usecase

import com.dynasty.ringsizer.features.settings.domain.repository.SettingsRepository

class BuildBackupJsonUseCase(
    private val repository: SettingsRepository
) {
    suspend operator fun invoke(): String = repository.buildBackupJson()
}