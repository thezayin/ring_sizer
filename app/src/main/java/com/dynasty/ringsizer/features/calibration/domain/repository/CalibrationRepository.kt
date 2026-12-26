package com.dynasty.ringsizer.features.calibration.domain.repository

import com.dynasty.ringsizer.core.datastore.domain.model.CalibrationData
import kotlinx.coroutines.flow.Flow

interface CalibrationRepository {
    val calibration: Flow<CalibrationData>
    suspend fun saveCalibration(data: CalibrationData)
    suspend fun clearCalibration()
}