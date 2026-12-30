package com.dynasty.ringsizer.core.datastore.domain.repository

import com.dynasty.ringsizer.core.common.sizing.MeasurementUnit
import com.dynasty.ringsizer.core.common.sizing.SizeSystem
import com.dynasty.ringsizer.core.datastore.domain.model.AppSettings
import com.dynasty.ringsizer.core.datastore.domain.model.AppThemeMode
import com.dynasty.ringsizer.core.datastore.domain.model.CalibrationData
import kotlinx.coroutines.flow.Flow

interface PreferencesRepository {
    val settings: Flow<AppSettings>
    val calibration: Flow<CalibrationData>

    suspend fun setWelcomeSeen(seen: Boolean)
    suspend fun setDefaultSizeSystem(system: SizeSystem)
    suspend fun setUnits(units: MeasurementUnit)
    suspend fun setHapticsEnabled(enabled: Boolean)
    suspend fun setThemeMode(mode: AppThemeMode)
    suspend fun setLastResultTab(system: SizeSystem)
    suspend fun setSkipPaperStripSteps(skip: Boolean)
    suspend fun setLastCircleDiameterMm(diameterMm: Double)

    suspend fun saveCalibration(data: CalibrationData)
    suspend fun clearCalibration()

    suspend fun getScreenChangeWarnedDensity(): Int
    suspend fun setScreenChangeWarnedDensity(densityDpi: Int)
}