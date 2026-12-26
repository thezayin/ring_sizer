package com.dynasty.ringsizer.features.tools.presentation.guideandtools

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dynasty.ringsizer.features.tools.presentation.guideandtools.components.GuideAndToolsScreenContent
import org.koin.androidx.compose.koinViewModel

@Composable
fun GuideAndToolsScreen(
    onBackClick: () -> Unit,
    onGuideClick: (String) -> Unit,
    onConverterClick: () -> Unit,
    onWidthGuideClick: () -> Unit
) {
    val viewModel: GuideAndToolsViewModel = koinViewModel()
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.onScreenShown()
    }

    GuideAndToolsScreenContent(
        state = state,
        onBackClick = onBackClick,
        onGuideClick = onGuideClick,
        onConverterClick = onConverterClick,
        onWidthGuideClick = onWidthGuideClick
    )
}