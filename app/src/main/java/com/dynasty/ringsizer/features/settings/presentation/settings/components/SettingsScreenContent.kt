package com.dynasty.ringsizer.features.settings.presentation.settings.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.dynasty.ringsizer.R
import com.dynasty.ringsizer.core.common.sizing.MeasurementUnit
import com.dynasty.ringsizer.core.common.sizing.SizeSystem
import com.dynasty.ringsizer.core.database.backup.RestoreMode
import com.dynasty.ringsizer.core.datastore.domain.model.AppThemeMode
import com.dynasty.ringsizer.features.settings.presentation.settings.state.SettingsState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun SettingsScreenContent(
    state: SettingsState,
    onBackClick: () -> Unit,
    onDefaultSystemSelected: (SizeSystem) -> Unit,
    onUnitsSelected: (MeasurementUnit) -> Unit,
    onHapticsToggled: (Boolean) -> Unit,
    onThemeSelected: (AppThemeMode) -> Unit,
    onRecalibrateClick: () -> Unit,
    onRecalibrateConfirm: () -> Unit,
    onRecalibrateDismiss: () -> Unit,
    onDeleteAllClick: () -> Unit,
    onDeleteAllConfirm: () -> Unit,
    onDeleteAllDismiss: () -> Unit,
    onBackupClick: () -> Unit,
    onRestoreClick: () -> Unit,
    onRestoreModeDismiss: () -> Unit,
    onRestoreModeConfirm: (RestoreMode) -> Unit,
    onSnackbarShown: () -> Unit,
    onErrorDialogDismiss: () -> Unit,
    onAboutClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val snackbarHostState = remember { SnackbarHostState() }
    var showSystemPicker by remember { mutableStateOf(false) }
    var showThemePicker by remember { mutableStateOf(false) }

    LaunchedEffect(state.showSnackbar) {
        if (state.showSnackbar && state.snackbarMessage.isNotBlank()) {
            snackbarHostState.showSnackbar(
                message = state.snackbarMessage,
                duration = SnackbarDuration.Short
            )
            onSnackbarShown()
        }
    }

    if (state.showErrorDialog) {
        AlertDialog(
            onDismissRequest = onErrorDialogDismiss,
            title = { Text(text = state.errorTitle) },
            text = { Text(text = state.errorBody) },
            confirmButton = {
                TextButton(onClick = onErrorDialogDismiss) {
                    Text(
                        text = stringResource(R.string.export_dismiss),
                        color = MaterialTheme.colorScheme.onBackground,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        )
    }

    if (state.showRecalibrateDialog) {
        RecalibrateConfirmDialog(
            onConfirm = onRecalibrateConfirm,
            onDismiss = onRecalibrateDismiss
        )
    }

    if (state.showDeleteAllDialog) {
        DeleteAllConfirmDialog(
            onConfirm = onDeleteAllConfirm,
            onDismiss = onDeleteAllDismiss
        )
    }

    if (state.showRestoreModeDialog) {
        RestoreModeDialog(
            onConfirm = onRestoreModeConfirm,
            onDismiss = onRestoreModeDismiss
        )
    }

    if (showSystemPicker) {
        SettingsPickerDialog(
            title = stringResource(R.string.settings_default_system),
            options = SizeSystem.entries.toList(),
            selected = state.defaultSystem,
            label = { stringResource(it.fullNameRes) },
            onSelect = onDefaultSystemSelected,
            onDismiss = { showSystemPicker = false }
        )
    }

    if (showThemePicker) {
        SettingsPickerDialog(
            title = stringResource(R.string.settings_theme),
            options = AppThemeMode.entries.toList(),
            selected = state.themeMode,
            label = { mode ->
                when (mode) {
                    AppThemeMode.SYSTEM -> stringResource(R.string.settings_theme_system)
                    AppThemeMode.LIGHT -> stringResource(R.string.settings_theme_light)
                    AppThemeMode.DARK -> stringResource(R.string.settings_theme_dark)
                }
            },
            onSelect = onThemeSelected,
            onDismiss = { showThemePicker = false }
        )
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { innerPadding ->
        if (!state.isInitialized) return@Scaffold

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            SettingsTopBar(onBackClick = onBackClick)

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                Spacer(modifier = Modifier.height(4.dp))

                // Measuring section
                SettingsSection(title = stringResource(R.string.settings_section_measuring)) {
                    SettingsRow(
                        title = stringResource(R.string.settings_default_system),
                        trailingText = stringResource(state.defaultSystem.labelRes),
                        onClick = { showSystemPicker = true }
                    )

                    SettingsSegmentedRow(
                        title = stringResource(R.string.settings_units),
                        options = MeasurementUnit.entries.toList(),
                        selected = state.units,
                        onSelect = onUnitsSelected,
                        label = { stringResource(it.labelRes) }
                    )

                    val calibrationSubtitle = if (state.isCalibrated) {
                        val referenceLabel = stringResource(state.calibration.referenceType.labelRes)
                        val dateStr = state.calibration.calibratedAtMillis?.let { millis ->
                            SimpleDateFormat("d MMM yyyy", Locale.getDefault()).format(Date(millis))
                        } ?: ""
                        stringResource(
                            R.string.settings_calibration_calibrated_fmt,
                            referenceLabel,
                            dateStr
                        )
                    } else {
                        stringResource(R.string.settings_calibration_not_calibrated)
                    }

                    SettingsRow(
                        title = stringResource(R.string.settings_calibration),
                        subtitle = calibrationSubtitle,
                        onClick = onRecalibrateClick
                    )

                    SettingsSwitchRow(
                        title = stringResource(R.string.settings_haptics),
                        checked = state.hapticsEnabled,
                        onCheckedChange = onHapticsToggled
                    )
                }

                // Appearance
                SettingsSection(title = stringResource(R.string.settings_section_appearance)) {
                    SettingsRow(
                        title = stringResource(R.string.settings_theme),
                        trailingText = stringResource(
                            when (state.themeMode) {
                                AppThemeMode.SYSTEM -> R.string.settings_theme_system
                                AppThemeMode.LIGHT -> R.string.settings_theme_light
                                AppThemeMode.DARK -> R.string.settings_theme_dark
                            }
                        ),
                        showBottomDivider = false,
                        onClick = { showThemePicker = true }
                    )
                }

                // Your data
                SettingsSection(title = stringResource(R.string.settings_section_data)) {
                    SettingsRow(
                        title = stringResource(R.string.settings_backup),
                        onClick = onBackupClick
                    )

                    SettingsRow(
                        title = stringResource(R.string.settings_restore),
                        onClick = onRestoreClick
                    )

                    SettingsRow(
                        title = stringResource(R.string.settings_delete_all),
                        isDestructive = true,
                        showBottomDivider = false,
                        onClick = onDeleteAllClick
                    )
                }

                // About
                SettingsSection(title = stringResource(R.string.settings_section_about)) {
                    SettingsRow(
                        title = stringResource(R.string.settings_about),
                        showBottomDivider = false,
                        onClick = onAboutClick
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}