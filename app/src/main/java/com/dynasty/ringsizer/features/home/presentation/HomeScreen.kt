package com.dynasty.ringsizer.features.home.presentation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dynasty.ringsizer.features.home.presentation.components.HomeScreenContent
import org.koin.androidx.compose.koinViewModel

@Composable
fun HomeScreen(
    onSettingsClick: () -> Unit,
    onCalibrateClick: () -> Unit,
    onSavedSizeClick: (String) -> Unit,
    onMatchRingClick: () -> Unit,
    onPaperStripClick: (skipSteps: Boolean) -> Unit,
    onSavedSizesClick: () -> Unit,
    onGiftModeClick: () -> Unit,
    onGuideClick: () -> Unit
) {
    val viewModel: HomeViewModel = koinViewModel()
    val state by viewModel.homeUiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.onScreenShown()
    }

    HomeScreenContent(
        isError = state.isError,
        snapshot = state.snapshot,
        sizingConfig = state.sizingConfig,
        enableGiftMode = state.enableGiftMode,
        enablePaperStrip = state.enablePaperStrip,
        onDismissError = viewModel::hideErrorDialog,
        onRetry = viewModel::onRetry,
        onSettingsClick = onSettingsClick,
        onCalibrateClick = onCalibrateClick,
        onHeroClick = onSavedSizeClick,
        onMatchRingClick = {
            viewModel.onMethodSelected("match_ring")
            onMatchRingClick()
        },
        onPaperStripClick = { skipSteps ->
            viewModel.onMethodSelected("paper_strip")
            onPaperStripClick(skipSteps)
        },
        onSavedSizesClick = onSavedSizesClick,
        onGiftModeClick = onGiftModeClick,
        onGuideClick = onGuideClick
    )
}