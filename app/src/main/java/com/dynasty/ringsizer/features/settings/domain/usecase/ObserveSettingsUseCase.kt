package com.dynasty.ringsizer.features.settings.domain.usecase

import com.dynasty.ringsizer.core.datastore.domain.model.AppSettings
import com.dynasty.ringsizer.features.settings.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow

class ObserveSettingsUseCase(
    private val repository: SettingsRepository
) {
    operator fun invoke(): Flow<AppSettings> = repository.settings
}