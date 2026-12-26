package com.dynasty.ringsizer.features.settings.data.repository

import androidx.room.withTransaction
import com.dynasty.ringsizer.core.common.sizing.MeasurementUnit
import com.dynasty.ringsizer.core.common.sizing.SizeSystem
import com.dynasty.ringsizer.core.database.RingSizerDatabase
import com.dynasty.ringsizer.core.database.backup.BackupPayload
import com.dynasty.ringsizer.core.database.backup.BackupRestoreHandler
import com.dynasty.ringsizer.core.database.backup.RestoreMode
import com.dynasty.ringsizer.core.database.backup.RestoreResult
import com.dynasty.ringsizer.core.database.dao.PersonDao
import com.dynasty.ringsizer.core.database.dao.SavedSizeDao
import com.dynasty.ringsizer.core.datastore.domain.model.AppSettings
import com.dynasty.ringsizer.core.datastore.domain.model.AppThemeMode
import com.dynasty.ringsizer.core.datastore.domain.model.CalibrationData
import com.dynasty.ringsizer.core.datastore.domain.repository.PreferencesRepository
import com.dynasty.ringsizer.features.settings.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class SettingsRepositoryImpl(
    private val preferencesRepository: PreferencesRepository,
    private val personDao: PersonDao,
    private val savedSizeDao: SavedSizeDao,
    private val backupRestoreHandler: BackupRestoreHandler,
    private val database: RingSizerDatabase
) : SettingsRepository {

    private val json = Json { ignoreUnknownKeys = true }

    override val settings: Flow<AppSettings> = preferencesRepository.settings
    override val calibration: Flow<CalibrationData> = preferencesRepository.calibration

    override suspend fun setDefaultSystem(system: SizeSystem) {
        // setDefaultSizeSystem also updates lastResultTab internally
        preferencesRepository.setDefaultSizeSystem(system)
    }

    override suspend fun setUnits(units: MeasurementUnit) {
        preferencesRepository.setUnits(units)
    }

    override suspend fun setHapticsEnabled(enabled: Boolean) {
        preferencesRepository.setHapticsEnabled(enabled)
    }

    override suspend fun setTheme(mode: AppThemeMode) {
        preferencesRepository.setThemeMode(mode)
    }

    override suspend fun buildBackupJson(): String {
        val people = personDao.getAll()
        val sizes = savedSizeDao.getAll()
        val payload = BackupPayload(
            exportedAtMillis = System.currentTimeMillis(),
            people = people,
            savedSizes = sizes
        )
        return json.encodeToString(payload)
    }

    override suspend fun restoreBackupJson(json: String, mode: RestoreMode): RestoreResult {
        val payload = this.json.decodeFromString<BackupPayload>(json)
        return backupRestoreHandler.restore(payload, mode)
    }

    override suspend fun deleteAllData() {
        database.withTransaction {
            savedSizeDao.deleteAll()
            personDao.deleteAllExceptMe()
        }
        preferencesRepository.clearCalibration()
    }

    override suspend fun getSavedSizeCount(): Int = savedSizeDao.getAll().size
}