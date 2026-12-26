package com.dynasty.ringsizer.features.measure.presentation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dynasty.ringsizer.features.measure.presentation.components.PaperStripStepsScreenContent
import org.koin.androidx.compose.koinViewModel

@Composable
fun PaperStripStepsScreen(
    onBackClick: () -> Unit,
    onReadyClick: () -> Unit
) {
    val viewModel: PaperStripViewModel = koinViewModel()
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.onStepsScreenShown()
        viewModel.loadSkipStepsSetting()
    }

    PaperStripStepsScreenContent(
        skipNextTime = state.dontShowStepsAgain,
        onBackClick = onBackClick,
        onSkipNextTimeChanged = viewModel::onDontShowStepsChanged,
        onContinueClick = {
            viewModel.onStepsReadyClick()
            onReadyClick()
        }
    )
}