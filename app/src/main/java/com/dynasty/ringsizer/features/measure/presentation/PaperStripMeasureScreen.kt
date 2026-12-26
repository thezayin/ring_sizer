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
import com.dynasty.ringsizer.features.measure.presentation.components.PaperStripMeasureScreenContent
import org.koin.androidx.compose.koinViewModel
import org.koin.compose.koinInject

@Composable
fun PaperStripMeasureScreen(
    onBackClick: () -> Unit,
    onHowToClick: () -> Unit,
    onSeeResult: (diameterMm: Double, isCalibrated: Boolean) -> Unit,
    onCalibrateClick: () -> Unit
) {
    val viewModel: PaperStripViewModel = koinViewModel()
    val preferencesRepository: PreferencesRepository = koinInject()
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val settings by preferencesRepository.settings.collectAsStateWithLifecycle(initialValue = null)
    val hapticsEnabled = settings?.hapticsEnabled ?: true
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        viewModel.onMeasureScreenShown()
        viewModel.initialize(fallbackYdpi = context.resources.displayMetrics.ydpi)
    }

    DisposableEffect(Unit) {
        val window = (context as? Activity)?.window
        window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        onDispose {
            window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }

    PaperStripMeasureScreenContent(
        state = state,
        hapticsEnabled = hapticsEnabled,
        onBackClick = onBackClick,
        onHowToClick = {
            viewModel.onHowToOpened()
            onHowToClick()
        },
        onCircumferenceChanged = viewModel::onCircumferenceChanged,
        onStep = viewModel::onStep,
        onSeeResultClick = { viewModel.onSeeResultClick(onSeeResult) },
        onShowAnywayClick = { viewModel.onShowAnyway(onSeeResult) },
        onDismissUnlikelyDialog = viewModel::onDismissUnlikelyDialog,
        onCalibrateClick = onCalibrateClick
    )
}