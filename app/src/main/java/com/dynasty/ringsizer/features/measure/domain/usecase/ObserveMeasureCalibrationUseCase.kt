package com.dynasty.ringsizer.features.measure.domain.usecase

import com.dynasty.ringsizer.core.datastore.domain.model.CalibrationData
import com.dynasty.ringsizer.features.measure.domain.repository.MeasureRepository
import kotlinx.coroutines.flow.Flow

class ObserveMeasureCalibrationUseCase(
    private val repository: MeasureRepository
) {
    operator fun invoke(): Flow<CalibrationData> = repository.calibration
}