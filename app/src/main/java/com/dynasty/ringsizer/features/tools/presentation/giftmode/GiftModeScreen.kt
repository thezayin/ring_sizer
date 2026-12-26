package com.dynasty.ringsizer.features.tools.presentation.giftmode

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dynasty.ringsizer.features.tools.presentation.giftmode.components.GiftModeScreenContent
import org.koin.androidx.compose.koinViewModel

@Composable
fun GiftModeScreen(
    onBackClick: () -> Unit,
    onMeasureRingClick: () -> Unit,
    onSecretGuideClick: () -> Unit
) {
    val viewModel: GiftModeViewModel = koinViewModel()
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.onScreenShown()
    }

    GiftModeScreenContent(
        state = state,
        onBackClick = onBackClick,
        onShowForPicker = viewModel::onShowForPicker,
        onHideForPicker = viewModel::onHideForPicker,
        onForSelected = viewModel::onForSelected,
        onMeasureRingClick = {
            viewModel.onMeasureRingClick()
            onMeasureRingClick()
        },
        onSecretGuideClick = {
            viewModel.onSecretGuideClick()
            onSecretGuideClick()
        }
    )
}