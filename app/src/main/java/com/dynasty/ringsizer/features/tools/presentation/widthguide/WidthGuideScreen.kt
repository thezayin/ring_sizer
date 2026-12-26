package com.dynasty.ringsizer.features.tools.presentation.widthguide

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dynasty.ringsizer.features.tools.presentation.widthguide.components.WidthGuideScreenContent
import org.koin.androidx.compose.koinViewModel

@Composable
fun WidthGuideScreen(
    onBackClick: () -> Unit
) {
    val viewModel: WidthGuideViewModel = koinViewModel()
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.initialize()
    }

    WidthGuideScreenContent(
        state = state,
        onBackClick = onBackClick,
        onWidthChanged = viewModel::onWidthChanged,
        onStep = viewModel::onStep
    )
}