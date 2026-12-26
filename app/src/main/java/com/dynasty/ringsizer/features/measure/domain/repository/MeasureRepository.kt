package com.dynasty.ringsizer.features.measure.domain.repository

import com.dynasty.ringsizer.core.datastore.domain.model.CalibrationData
import kotlinx.coroutines.flow.Flow

interface MeasureRepository {
    val calibration: Flow<CalibrationData>
    suspend fun getLastCircleDiameterMm(): Double
    suspend fun setLastCircleDiameterMm(diameterMm: Double)
    suspend fun getSkipPaperStripSteps(): Boolean
    suspend fun setSkipPaperStripSteps(skip: Boolean)
}