package com.dynasty.ringsizer.features.settings.domain.usecase

import com.dynasty.ringsizer.core.datastore.domain.model.AppThemeMode
import com.dynasty.ringsizer.features.settings.domain.repository.SettingsRepository

class SetThemeUseCase(
    private val repository: SettingsRepository
) {
    suspend operator fun invoke(mode: AppThemeMode) = repository.setTheme(mode)
}