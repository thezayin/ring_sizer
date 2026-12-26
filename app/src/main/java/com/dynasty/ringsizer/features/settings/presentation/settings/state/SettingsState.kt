package com.dynasty.ringsizer.features.settings.presentation.settings.state

import com.dynasty.ringsizer.core.common.sizing.MeasurementUnit
import com.dynasty.ringsizer.core.common.sizing.SizeSystem
import com.dynasty.ringsizer.core.datastore.domain.model.AppThemeMode
import com.dynasty.ringsizer.core.datastore.domain.model.CalibrationData

data class SettingsState(
    val isInitialized: Boolean = false,
    val defaultSystem: SizeSystem = SizeSystem.US,
    val units: MeasurementUnit = MeasurementUnit.MM,
    val hapticsEnabled: Boolean = true,
    val themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    val calibration: CalibrationData = CalibrationData(),
    val showRecalibrateDialog: Boolean = false,
    val showDeleteAllDialog: Boolean = false,
    val showRestoreModeDialog: Boolean = false,
    val pendingBackup: PendingBackup? = null,
    val pendingRestoreJson: String? = null,
    val isWorking: Boolean = false,
    val showErrorDialog: Boolean = false,
    val errorTitle: String = "",
    val errorBody: String = "",
    val showSnackbar: Boolean = false,
    val snackbarMessage: String = ""
) {
    val isCalibrated: Boolean
        get() = calibration.isCalibrated
}

data class PendingBackup(
    val json: String,
    val filename: String,
    val sizeCount: Int
)