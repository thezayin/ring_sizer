package com.dynasty.ringsizer.features.settings.domain.usecase

import com.dynasty.ringsizer.core.database.backup.RestoreMode
import com.dynasty.ringsizer.core.database.backup.RestoreResult
import com.dynasty.ringsizer.features.settings.domain.repository.SettingsRepository

class RestoreBackupJsonUseCase(
    private val repository: SettingsRepository
) {
    suspend operator fun invoke(json: String, mode: RestoreMode): RestoreResult =
        repository.restoreBackupJson(json, mode)
}