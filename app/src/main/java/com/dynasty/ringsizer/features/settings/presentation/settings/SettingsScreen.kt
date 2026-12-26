package com.dynasty.ringsizer.features.settings.presentation.settings

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dynasty.ringsizer.features.settings.presentation.settings.components.SettingsScreenContent
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.koin.androidx.compose.koinViewModel
import timber.log.Timber

@Composable
fun SettingsScreen(
    onBackClick: () -> Unit,
    onNavigateToCalibration: () -> Unit,
    onNavigateToAbout: () -> Unit
) {
    val viewModel: SettingsViewModel = koinViewModel()
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        viewModel.initialize()
    }

    val backupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        val pending = state.pendingBackup
        if (uri != null && pending != null) {
            val contentResolver = context.contentResolver
            scope.launch {
                val success = withContext(Dispatchers.IO) {
                    try {
                        contentResolver.openOutputStream(uri)?.use { os ->
                            os.write(pending.json.toByteArray())
                            true
                        } ?: false
                    } catch (e: Exception) {
                        Timber.tag("SettingsScreen").e(e, "Failed to write backup")
                        false
                    }
                }
                viewModel.onBackupFileSaved(success)
            }
        } else {
            viewModel.onBackupCancelled()
        }
    }

    val restoreLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            val contentResolver = context.contentResolver
            scope.launch {
                val json = withContext(Dispatchers.IO) {
                    try {
                        contentResolver.openInputStream(uri)?.use { input ->
                            input.bufferedReader().readText()
                        }
                    } catch (e: Exception) {
                        Timber.tag("SettingsScreen").e(e, "Failed to read backup")
                        null
                    }
                }
                if (!json.isNullOrBlank()) {
                    viewModel.onRestoreJsonLoaded(json)
                } else {
                    viewModel.onRestoreLoadFailed()
                }
            }
        }
        // Else user cancelled — no action
    }

    LaunchedEffect(state.pendingBackup) {
        state.pendingBackup?.let { pending ->
            backupLauncher.launch(pending.filename)
        }
    }

    SettingsScreenContent(
        state = state,
        onBackClick = onBackClick,
        onDefaultSystemSelected = viewModel::onDefaultSystemSelected,
        onUnitsSelected = viewModel::onUnitsSelected,
        onHapticsToggled = viewModel::onHapticsToggled,
        onThemeSelected = viewModel::onThemeSelected,
        onRecalibrateClick = viewModel::onRecalibrateClick,
        onRecalibrateConfirm = {
            viewModel.onRecalibrateConfirm()
            onNavigateToCalibration()
        },
        onRecalibrateDismiss = viewModel::onRecalibrateDismiss,
        onDeleteAllClick = viewModel::onDeleteAllClick,
        onDeleteAllConfirm = viewModel::onDeleteAllConfirm,
        onDeleteAllDismiss = viewModel::onDeleteAllDismiss,
        onBackupClick = viewModel::onBackupClick,
        onRestoreClick = { restoreLauncher.launch(arrayOf("*/*")) },
        onRestoreModeDismiss = viewModel::onRestoreModeDismiss,
        onRestoreModeConfirm = viewModel::onRestoreModeConfirm,
        onSnackbarShown = viewModel::onSnackbarShown,
        onErrorDialogDismiss = viewModel::onErrorDialogDismiss,
        onAboutClick = onNavigateToAbout
    )
}