package com.dynasty.ringsizer.features.calibration.domain.usecase

import com.dynasty.ringsizer.core.datastore.domain.model.CalibrationData
import com.dynasty.ringsizer.features.calibration.domain.repository.CalibrationRepository
import kotlinx.coroutines.flow.Flow

class ObserveCalibrationUseCase(
    private val repository: CalibrationRepository
) {
    operator fun invoke(): Flow<CalibrationData> = repository.calibration
}