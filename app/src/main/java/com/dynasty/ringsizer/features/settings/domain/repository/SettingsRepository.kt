package com.dynasty.ringsizer.features.settings.domain.repository

import com.dynasty.ringsizer.core.common.sizing.MeasurementUnit
import com.dynasty.ringsizer.core.common.sizing.SizeSystem
import com.dynasty.ringsizer.core.database.backup.RestoreMode
import com.dynasty.ringsizer.core.database.backup.RestoreResult
import com.dynasty.ringsizer.core.datastore.domain.model.AppSettings
import com.dynasty.ringsizer.core.datastore.domain.model.AppThemeMode
import com.dynasty.ringsizer.core.datastore.domain.model.CalibrationData
import kotlinx.coroutines.flow.Flow

interface SettingsRepository {
    val settings: Flow<AppSettings>
    val calibration: Flow<CalibrationData>

    suspend fun setDefaultSystem(system: SizeSystem)
    suspend fun setUnits(units: MeasurementUnit)
    suspend fun setHapticsEnabled(enabled: Boolean)
    suspend fun setTheme(mode: AppThemeMode)

    suspend fun buildBackupJson(): String
    suspend fun restoreBackupJson(json: String, mode: RestoreMode): RestoreResult
    suspend fun deleteAllData()
    suspend fun getSavedSizeCount(): Int
}