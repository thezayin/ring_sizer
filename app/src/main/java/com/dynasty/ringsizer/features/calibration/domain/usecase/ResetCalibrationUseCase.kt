package com.dynasty.ringsizer.features.calibration.domain.usecase

import com.dynasty.ringsizer.features.calibration.domain.repository.CalibrationRepository

class ResetCalibrationUseCase(
    private val repository: CalibrationRepository
) {
    suspend operator fun invoke() {
        repository.clearCalibration()
    }
}