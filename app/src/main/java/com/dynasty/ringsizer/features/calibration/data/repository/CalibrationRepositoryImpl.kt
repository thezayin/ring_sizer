package com.dynasty.ringsizer.features.calibration.data.repository

import com.dynasty.ringsizer.core.datastore.domain.model.CalibrationData
import com.dynasty.ringsizer.core.datastore.domain.repository.PreferencesRepository
import com.dynasty.ringsizer.features.calibration.domain.repository.CalibrationRepository
import kotlinx.coroutines.flow.Flow

class CalibrationRepositoryImpl(
    private val preferencesRepository: PreferencesRepository
) : CalibrationRepository {

    override val calibration: Flow<CalibrationData> = preferencesRepository.calibration

    override suspend fun saveCalibration(data: CalibrationData) {
        preferencesRepository.saveCalibration(data)
    }

    override suspend fun clearCalibration() {
        preferencesRepository.clearCalibration()
    }
}