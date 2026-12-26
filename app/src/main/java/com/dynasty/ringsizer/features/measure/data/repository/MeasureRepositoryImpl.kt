package com.dynasty.ringsizer.features.measure.data.repository

import com.dynasty.ringsizer.core.common.sizing.RingSizingMath
import com.dynasty.ringsizer.core.datastore.domain.model.CalibrationData
import com.dynasty.ringsizer.core.datastore.domain.repository.PreferencesRepository
import com.dynasty.ringsizer.features.measure.domain.repository.MeasureRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class MeasureRepositoryImpl(
    private val preferencesRepository: PreferencesRepository
) : MeasureRepository {

    override val calibration: Flow<CalibrationData> = preferencesRepository.calibration

    override suspend fun getLastCircleDiameterMm(): Double {
        return runCatching {
            preferencesRepository.settings.first().lastCircleDiameterMm
        }.getOrDefault(RingSizingMath.DEFAULT_DIAMETER_MM)
    }

    override suspend fun setLastCircleDiameterMm(diameterMm: Double) {
        preferencesRepository.setLastCircleDiameterMm(diameterMm)
    }

    override suspend fun getSkipPaperStripSteps(): Boolean {
        return runCatching {
            preferencesRepository.settings.first().skipPaperStripSteps
        }.getOrDefault(false)
    }

    override suspend fun setSkipPaperStripSteps(skip: Boolean) {
        preferencesRepository.setSkipPaperStripSteps(skip)
    }
}