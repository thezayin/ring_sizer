package com.dynasty.ringsizer.features.settings.domain.usecase

import com.dynasty.ringsizer.core.common.sizing.MeasurementUnit
import com.dynasty.ringsizer.features.settings.domain.repository.SettingsRepository

class SetUnitsUseCase(
    private val repository: SettingsRepository
) {
    suspend operator fun invoke(units: MeasurementUnit) = repository.setUnits(units)
}