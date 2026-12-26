package com.dynasty.ringsizer.features.settings.presentation.settings.event

import com.dynasty.ringsizer.core.common.sizing.MeasurementUnit
import com.dynasty.ringsizer.core.common.sizing.SizeSystem
import com.dynasty.ringsizer.core.database.backup.RestoreMode
import com.dynasty.ringsizer.core.datastore.domain.model.AppThemeMode

sealed interface SettingsEvents {
    data class DefaultSystemSelected(val system: SizeSystem) : SettingsEvents
    data class UnitsSelected(val units: MeasurementUnit) : SettingsEvents
    data class HapticsToggled(val enabled: Boolean) : SettingsEvents
    data class ThemeSelected(val mode: AppThemeMode) : SettingsEvents

    data object RecalibrateClick : SettingsEvents
    data object RecalibrateConfirm : SettingsEvents
    data object RecalibrateDismiss : SettingsEvents

    data object DeleteAllClick : SettingsEvents
    data object DeleteAllConfirm : SettingsEvents
    data object DeleteAllDismiss : SettingsEvents

    data object BackupClick : SettingsEvents
    data class BackupFileSaved(val success: Boolean) : SettingsEvents
    data object BackupCancelled : SettingsEvents
    data object BackupBuildFailed : SettingsEvents

    data class RestoreJsonLoaded(val json: String) : SettingsEvents
    data object RestoreLoadFailed : SettingsEvents

    data object RestoreModeDismiss : SettingsEvents
    data class RestoreModeConfirm(val mode: RestoreMode) : SettingsEvents

    data object SnackbarShown : SettingsEvents
    data object ErrorDialogDismiss : SettingsEvents
}