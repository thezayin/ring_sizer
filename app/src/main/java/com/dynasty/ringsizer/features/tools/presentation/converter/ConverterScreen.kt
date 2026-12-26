package com.dynasty.ringsizer.features.tools.presentation.converter

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dynasty.ringsizer.features.tools.presentation.converter.components.ConverterFullChartDialog
import com.dynasty.ringsizer.features.tools.presentation.converter.components.ConverterScreenContent
import org.koin.androidx.compose.koinViewModel

@Composable
fun ConverterScreen(
    onBackClick: () -> Unit
) {
    val viewModel: ConverterViewModel = koinViewModel()
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.initialize()
    }

    val conversion = state.conversion ?: return

    ConverterScreenContent(
        selectedSystem = state.selectedSystem,
        conversion = conversion,
        onBackClick = onBackClick,
        onSystemSelected = viewModel::onSystemSelected,
        onDecrement = { viewModel.onStep(-0.25) },
        onIncrement = { viewModel.onStep(0.25) },
        onCopyClick = viewModel::onCopyClick,
        onFullChartClick = viewModel::onFullChartClick
    )

    if (state.showFullChart) {
        ConverterFullChartDialog(onDismiss = viewModel::onFullChartDismiss)
    }
}