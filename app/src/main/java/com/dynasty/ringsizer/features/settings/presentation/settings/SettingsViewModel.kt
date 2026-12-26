package com.dynasty.ringsizer.features.settings.presentation.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dynasty.ringsizer.core.analytics.domain.model.AnalyticsEvent
import com.dynasty.ringsizer.core.analytics.domain.repository.Analytics
import com.dynasty.ringsizer.core.common.sizing.MeasurementUnit
import com.dynasty.ringsizer.core.common.sizing.SizeSystem
import com.dynasty.ringsizer.core.database.backup.RestoreMode
import com.dynasty.ringsizer.core.datastore.domain.model.AppThemeMode
import com.dynasty.ringsizer.features.settings.domain.usecase.BuildBackupJsonUseCase
import com.dynasty.ringsizer.features.settings.domain.usecase.DeleteAllDataUseCase
import com.dynasty.ringsizer.features.settings.domain.usecase.GetSavedSizeCountUseCase
import com.dynasty.ringsizer.features.settings.domain.usecase.ObserveCalibrationUseCase
import com.dynasty.ringsizer.features.settings.domain.usecase.ObserveSettingsUseCase
import com.dynasty.ringsizer.features.settings.domain.usecase.RestoreBackupJsonUseCase
import com.dynasty.ringsizer.features.settings.domain.usecase.SetDefaultSystemUseCase
import com.dynasty.ringsizer.features.settings.domain.usecase.SetHapticsUseCase
import com.dynasty.ringsizer.features.settings.domain.usecase.SetThemeUseCase
import com.dynasty.ringsizer.features.settings.domain.usecase.SetUnitsUseCase
import com.dynasty.ringsizer.features.settings.presentation.settings.event.SettingsEvents
import com.dynasty.ringsizer.features.settings.presentation.settings.state.PendingBackup
import com.dynasty.ringsizer.features.settings.presentation.settings.state.SettingsState
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import timber.log.Timber
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class SettingsViewModel(
    private val observeSettingsUseCase: ObserveSettingsUseCase,
    private val observeCalibrationUseCase: ObserveCalibrationUseCase,
    private val setDefaultSystemUseCase: SetDefaultSystemUseCase,
    private val setUnitsUseCase: SetUnitsUseCase,
    private val setHapticsUseCase: SetHapticsUseCase,
    private val setThemeUseCase: SetThemeUseCase,
    private val buildBackupJsonUseCase: BuildBackupJsonUseCase,
    private val restoreBackupJsonUseCase: RestoreBackupJsonUseCase,
    private val deleteAllDataUseCase: DeleteAllDataUseCase,
    private val getSavedSizeCountUseCase: GetSavedSizeCountUseCase,
    private val analytics: Analytics
) : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsState())
    val uiState = _uiState.asStateFlow()

    private fun handleEvent(event: SettingsEvents) {
        when (event) {
            is SettingsEvents.DefaultSystemSelected -> handleDefaultSystem(event.system)
            is SettingsEvents.UnitsSelected -> handleUnits(event.units)
            is SettingsEvents.HapticsToggled -> handleHaptics(event.enabled)
            is SettingsEvents.ThemeSelected -> handleTheme(event.mode)

            SettingsEvents.RecalibrateClick -> _uiState.update {
                it.copy(showRecalibrateDialog = true)
            }
            SettingsEvents.RecalibrateConfirm -> _uiState.update {
                it.copy(showRecalibrateDialog = false)
            }
            SettingsEvents.RecalibrateDismiss -> _uiState.update {
                it.copy(showRecalibrateDialog = false)
            }

            SettingsEvents.DeleteAllClick -> _uiState.update {
                it.copy(showDeleteAllDialog = true)
            }
            SettingsEvents.DeleteAllConfirm -> handleDeleteAllConfirm()
            SettingsEvents.DeleteAllDismiss -> _uiState.update {
                it.copy(showDeleteAllDialog = false)
            }

            SettingsEvents.BackupClick -> handleBackupClick()
            is SettingsEvents.BackupFileSaved -> handleBackupFileSaved(event.success)
            SettingsEvents.BackupCancelled -> _uiState.update {
                it.copy(pendingBackup = null)
            }
            SettingsEvents.BackupBuildFailed -> _uiState.update {
                it.copy(
                    pendingBackup = null,
                    showErrorDialog = true,
                    errorTitle = "Could not save backup",
                    errorBody = "Something went wrong while preparing the backup."
                )
            }

            is SettingsEvents.RestoreJsonLoaded -> handleRestoreJsonLoaded(event.json)
            SettingsEvents.RestoreLoadFailed -> _uiState.update {
                it.copy(
                    showErrorDialog = true,
                    errorTitle = "Could not restore",
                    errorBody = "The file could not be read."
                )
            }

            SettingsEvents.RestoreModeDismiss -> _uiState.update {
                it.copy(showRestoreModeDialog = false, pendingRestoreJson = null)
            }
            is SettingsEvents.RestoreModeConfirm -> handleRestoreConfirm(event.mode)

            SettingsEvents.SnackbarShown -> _uiState.update {
                it.copy(showSnackbar = false)
            }
            SettingsEvents.ErrorDialogDismiss -> _uiState.update {
                it.copy(showErrorDialog = false)
            }
        }
    }

    fun initialize() {
        if (_uiState.value.isInitialized) return

        viewModelScope.launch {
            combine(
                observeSettingsUseCase(),
                observeCalibrationUseCase()
            ) { settings, calibration ->
                settings to calibration
            }
                .catch { e ->
                    if (e is CancellationException) throw e
                    Timber.tag("SettingsVM").e(e, "Failed to observe settings")
                }
                .collect { (settings, calibration) ->
                    _uiState.update {
                        it.copy(
                            isInitialized = true,
                            defaultSystem = settings.defaultSizeSystem,
                            units = settings.units,
                            hapticsEnabled = settings.hapticsEnabled,
                            themeMode = settings.themeMode,
                            calibration = calibration
                        )
                    }
                }
        }

        analytics.logEvent(AnalyticsEvent.ScreenView("settings"))
    }

    fun onDefaultSystemSelected(system: SizeSystem) =
        handleEvent(SettingsEvents.DefaultSystemSelected(system))

    fun onUnitsSelected(units: MeasurementUnit) =
        handleEvent(SettingsEvents.UnitsSelected(units))

    fun onHapticsToggled(enabled: Boolean) =
        handleEvent(SettingsEvents.HapticsToggled(enabled))

    fun onThemeSelected(mode: AppThemeMode) =
        handleEvent(SettingsEvents.ThemeSelected(mode))

    fun onRecalibrateClick() = handleEvent(SettingsEvents.RecalibrateClick)
    fun onRecalibrateConfirm() = handleEvent(SettingsEvents.RecalibrateConfirm)
    fun onRecalibrateDismiss() = handleEvent(SettingsEvents.RecalibrateDismiss)

    fun onDeleteAllClick() = handleEvent(SettingsEvents.DeleteAllClick)
    fun onDeleteAllConfirm() = handleEvent(SettingsEvents.DeleteAllConfirm)
    fun onDeleteAllDismiss() = handleEvent(SettingsEvents.DeleteAllDismiss)

    fun onBackupClick() = handleEvent(SettingsEvents.BackupClick)
    fun onBackupCancelled() = handleEvent(SettingsEvents.BackupCancelled)
    fun onBackupFileSaved(success: Boolean) =
        handleEvent(SettingsEvents.BackupFileSaved(success))

    fun onRestoreJsonLoaded(json: String) =
        handleEvent(SettingsEvents.RestoreJsonLoaded(json))

    fun onRestoreLoadFailed() = handleEvent(SettingsEvents.RestoreLoadFailed)

    fun onRestoreModeDismiss() = handleEvent(SettingsEvents.RestoreModeDismiss)
    fun onRestoreModeConfirm(mode: RestoreMode) =
        handleEvent(SettingsEvents.RestoreModeConfirm(mode))

    fun onSnackbarShown() = handleEvent(SettingsEvents.SnackbarShown)
    fun onErrorDialogDismiss() = handleEvent(SettingsEvents.ErrorDialogDismiss)

    // ── Handlers ──────────────────────────────────────────────────────────

    private fun handleDefaultSystem(system: SizeSystem) {
        if (_uiState.value.defaultSystem == system) return
        analytics.logEvent(
            AnalyticsEvent.SettingChanged(key = "default_size_system", value = system.name.lowercase())
        )
        viewModelScope.launch {
            runCatching { setDefaultSystemUseCase(system) }
                .onFailure { e -> Timber.tag("SettingsVM").e(e, "Failed to save default system") }
        }
    }

    private fun handleUnits(units: MeasurementUnit) {
        if (_uiState.value.units == units) return
        analytics.logEvent(
            AnalyticsEvent.SettingChanged(key = "units", value = units.name.lowercase())
        )
        viewModelScope.launch {
            runCatching { setUnitsUseCase(units) }
                .onFailure { e -> Timber.tag("SettingsVM").e(e, "Failed to save units") }
        }
    }

    private fun handleHaptics(enabled: Boolean) {
        if (_uiState.value.hapticsEnabled == enabled) return
        analytics.logEvent(
            AnalyticsEvent.SettingChanged(key = "haptics", value = enabled.toString())
        )
        viewModelScope.launch {
            runCatching { setHapticsUseCase(enabled) }
                .onFailure { e -> Timber.tag("SettingsVM").e(e, "Failed to save haptics") }
        }
    }

    private fun handleTheme(mode: AppThemeMode) {
        if (_uiState.value.themeMode == mode) return
        analytics.logEvent(
            AnalyticsEvent.SettingChanged(key = "theme", value = mode.name.lowercase())
        )
        viewModelScope.launch {
            runCatching { setThemeUseCase(mode) }
                .onFailure { e -> Timber.tag("SettingsVM").e(e, "Failed to save theme") }
        }
    }

    private fun handleDeleteAllConfirm() {
        _uiState.update { it.copy(showDeleteAllDialog = false, isWorking = true) }

        viewModelScope.launch {
            try {
                deleteAllDataUseCase()
                analytics.logEvent(AnalyticsEvent.DeleteAllDataConfirmed)
                _uiState.update {
                    it.copy(
                        isWorking = false,
                        showSnackbar = true,
                        snackbarMessage = "All data deleted"
                    )
                }
            } catch (e: Exception) {
                Timber.tag("SettingsVM").e(e, "Failed to delete all data")
                _uiState.update {
                    it.copy(
                        isWorking = false,
                        showErrorDialog = true,
                        errorTitle = "Could not delete data",
                        errorBody = e.message ?: "Something went wrong."
                    )
                }
            }
        }
    }

    private fun handleBackupClick() {
        _uiState.update { it.copy(isWorking = true) }

        viewModelScope.launch {
            try {
                val json = buildBackupJsonUseCase()
                val count = runCatching { getSavedSizeCountUseCase() }.getOrDefault(0)
                val filename = buildBackupFilename()
                _uiState.update {
                    it.copy(
                        isWorking = false,
                        pendingBackup = PendingBackup(
                            json = json,
                            filename = filename,
                            sizeCount = count
                        )
                    )
                }
            } catch (e: Exception) {
                Timber.tag("SettingsVM").e(e, "Failed to build backup")
                handleEvent(SettingsEvents.BackupBuildFailed)
            }
        }
    }

    private fun handleBackupFileSaved(success: Boolean) {
        val pending = _uiState.value.pendingBackup
        _uiState.update { it.copy(pendingBackup = null) }

        if (success && pending != null) {
            analytics.logEvent(AnalyticsEvent.BackupSaved(sizeCount = pending.sizeCount))
            _uiState.update {
                it.copy(showSnackbar = true, snackbarMessage = "Backup saved")
            }
        } else {
            _uiState.update {
                it.copy(
                    showErrorDialog = true,
                    errorTitle = "Could not save backup",
                    errorBody = "The file could not be written."
                )
            }
        }
    }

    private fun handleRestoreJsonLoaded(json: String) {
        _uiState.update {
            it.copy(
                showRestoreModeDialog = true,
                pendingRestoreJson = json
            )
        }
    }

    private fun handleRestoreConfirm(mode: RestoreMode) {
        val json = _uiState.value.pendingRestoreJson
        if (json == null) {
            _uiState.update { it.copy(showRestoreModeDialog = false) }
            return
        }

        _uiState.update {
            it.copy(
                showRestoreModeDialog = false,
                pendingRestoreJson = null,
                isWorking = true
            )
        }

        viewModelScope.launch {
            try {
                val result = restoreBackupJsonUseCase(json, mode)
                analytics.logEvent(
                    AnalyticsEvent.BackupRestored(
                        mode = mode.name.lowercase(),
                        sizeCount = result.sizeCount
                    )
                )
                _uiState.update {
                    it.copy(
                        isWorking = false,
                        showSnackbar = true,
                        snackbarMessage = "Backup restored"
                    )
                }
            } catch (e: Exception) {
                Timber.tag("SettingsVM").e(e, "Failed to restore backup")
                analytics.logEvent(
                    AnalyticsEvent.BackupRestoreFailed(reason = e.message ?: "unknown")
                )
                _uiState.update {
                    it.copy(
                        isWorking = false,
                        showErrorDialog = true,
                        errorTitle = "Could not restore",
                        errorBody = e.message ?: "The file could not be restored."
                    )
                }
            }
        }
    }

    private fun buildBackupFilename(): String {
        val date = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        return "ring-sizer-backup-$date.json"
    }
}