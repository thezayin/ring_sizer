package com.dynasty.ringsizer.features.measure.presentation

import android.app.Activity
import android.view.WindowManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dynasty.ringsizer.core.datastore.domain.repository.PreferencesRepository
import com.dynasty.ringsizer.features.measure.presentation.components.MatchRingScreenContent
import org.koin.androidx.compose.koinViewModel
import org.koin.compose.koinInject

@Composable
fun MatchRingScreen(
    onBackClick: () -> Unit,
    onSeeResult: (diameterMm: Double, isCalibrated: Boolean) -> Unit,
    onCalibrateClick: () -> Unit
) {
    val viewModel: MatchRingViewModel = koinViewModel()
    val preferencesRepository: PreferencesRepository = koinInject()
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val settings by preferencesRepository.settings.collectAsStateWithLifecycle(initialValue = null)
    val hapticsEnabled = settings?.hapticsEnabled ?: true
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        viewModel.onScreenShown()
        viewModel.initialize(fallbackXdpi = context.resources.displayMetrics.xdpi)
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
        hapticsEnabled = hapticsEnabled,
        onBackClick = onBackClick,
        onDiameterChanged = viewModel::onDiameterChanged,
        onStep = viewModel::onStep,
        onReadoutClick = viewModel::onKeypadOpen,
        onKeypadDismiss = viewModel::onKeypadDismiss,
        onKeypadConfirm = viewModel::onKeypadConfirm,
        onSeeResultClick = { viewModel.onSeeResultClick(onSeeResult) },
        onShowAnywayClick = { viewModel.onShowAnyway(onSeeResult) },
        onDismissUnlikelyDialog = viewModel::onDismissUnlikelyDialog,
        onCalibrateClick = onCalibrateClick
    )
}