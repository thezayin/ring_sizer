package com.dynasty.ringsizer.features.calibration.presentation

import android.app.Activity
import android.view.WindowManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dynasty.ringsizer.core.common.sizing.CalibrationReference
import com.dynasty.ringsizer.core.datastore.domain.repository.PreferencesRepository
import com.dynasty.ringsizer.core.navigation.CalibrationSource
import com.dynasty.ringsizer.features.calibration.presentation.components.CalibrationScreenContent
import org.koin.androidx.compose.koinViewModel
import org.koin.compose.koinInject

@Composable
fun CalibrationScreen(
    source: CalibrationSource,
    onBackClick: () -> Unit,
    onFinished: (CalibrationReference, Double) -> Unit
) {
    val viewModel: CalibrationViewModel = koinViewModel()
    val preferencesRepository: PreferencesRepository = koinInject()
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val settings by preferencesRepository.settings.collectAsStateWithLifecycle(initialValue = null)
    val hapticsEnabled = settings?.hapticsEnabled ?: true
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        val metrics = context.resources.displayMetrics
        viewModel.initialize(
            fallbackXdpi = metrics.xdpi,
            screenWidthPx = metrics.widthPixels,
            screenDensityDpi = metrics.densityDpi,
            source = source
        )
    }

    DisposableEffect(Unit) {
        val window = (context as? Activity)?.window
        window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        onDispose {
            window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }

    CalibrationScreenContent(
        state = state,
        showIntro = source != CalibrationSource.ONBOARDING,
        hapticsEnabled = hapticsEnabled,
        onBackClick = onBackClick,
        onReferenceSelected = viewModel::onReferenceSelected,
        onCustomWidthChanged = viewModel::onCustomWidthChanged,
        onObjectWidthUnitToggled = viewModel::onObjectWidthUnitToggled,
        onObjectWidthPxChanged = viewModel::onObjectWidthPxChanged,
        onNudgePx = viewModel::onNudgePx,
        onResetAdjustment = viewModel::onResetAdjustment,
        onSaveClick = { viewModel.onSaveClick(onSaved = onFinished) },
        onSaveAnywayClick = { viewModel.onConfirmScaleWarningSave(onSaved = onFinished) },
        onDismissScaleWarning = viewModel::onDismissScaleWarning,
        onResetClick = { viewModel.onResetClick() },
        onDismissError = viewModel::hideErrorDialog
    )
}