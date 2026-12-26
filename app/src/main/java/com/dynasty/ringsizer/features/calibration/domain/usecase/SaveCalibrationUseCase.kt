package com.dynasty.ringsizer.features.calibration.domain.usecase

import com.dynasty.ringsizer.core.datastore.domain.model.CalibrationData
import com.dynasty.ringsizer.features.calibration.domain.repository.CalibrationRepository

class SaveCalibrationUseCase(
    private val repository: CalibrationRepository
) {
    suspend operator fun invoke(data: CalibrationData) {
        repository.saveCalibration(data)
    }
}