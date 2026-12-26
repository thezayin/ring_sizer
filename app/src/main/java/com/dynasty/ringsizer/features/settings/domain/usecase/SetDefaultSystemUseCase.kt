package com.dynasty.ringsizer.features.settings.domain.usecase

import com.dynasty.ringsizer.core.common.sizing.SizeSystem
import com.dynasty.ringsizer.features.settings.domain.repository.SettingsRepository

class SetDefaultSystemUseCase(
    private val repository: SettingsRepository
) {
    suspend operator fun invoke(system: SizeSystem) = repository.setDefaultSystem(system)
}