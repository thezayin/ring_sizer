package com.dynasty.ringsizer.features.settings.domain.usecase

import com.dynasty.ringsizer.core.datastore.domain.model.CalibrationData
import com.dynasty.ringsizer.features.settings.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow

class ObserveCalibrationUseCase(
    private val repository: SettingsRepository
) {
    operator fun invoke(): Flow<CalibrationData> = repository.calibration
}