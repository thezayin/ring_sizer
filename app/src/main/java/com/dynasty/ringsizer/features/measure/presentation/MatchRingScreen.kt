package com.dynasty.ringsizer.features.measure.presentation

import android.app.Activity
import android.view.WindowManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dynasty.ringsizer.features.measure.presentation.components.MatchRingScreenContent
import org.koin.androidx.compose.koinViewModel

@Composable
fun MatchRingScreen(
    onBackClick: () -> Unit,
    onSeeResult: (diameterMm: Double, isCalibrated: Boolean) -> Unit,
    onCalibrateClick: () -> Unit
) {
    val viewModel: MatchRingViewModel = koinViewModel()
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        val metrics = context.resources.displayMetrics
        viewModel.onScreenShown()
        viewModel.initialize(
            fallbackXdpi = metrics.xdpi,
            currentDensityDpi = metrics.densityDpi
        )
    }

    DisposableEffect(Unit) {
        val window = (context as? Activity)?.window
        window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        onDispose {
            window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }

    MatchRingScreenContent(
        state = state,
        onBackClick = onBackClick,
        onDiameterChanged = viewModel::onDiameterChanged,
        onStep = viewModel::onStep,
        onPinch = viewModel::onPinch,
        onSeeResultClick = { viewModel.onSeeResultClick(onSeeResult) },
        onShowAnywayClick = { viewModel.onShowAnyway(onSeeResult) },
        onDismissUnlikelyDialog = viewModel::onDismissUnlikelyDialog,
        onCalibrateClick = onCalibrateClick,
        onKeypadOpen = viewModel::onKeypadOpen,
        onKeypadDismiss = viewModel::onKeypadDismiss,
        onKeypadConfirm = viewModel::onKeypadConfirm,
        onScreenChangedDismiss = viewModel::onScreenChangedDismiss,
        onScreenChangedCalibrate = {
            viewModel.onScreenChangedCalibrate()
            onCalibrateClick()
        }
    )
}