package com.dynasty.ringsizer.features.tools.presentation.guidearticle

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dynasty.ringsizer.features.tools.presentation.guidearticle.components.GuideArticleScreenContent
import org.koin.androidx.compose.koinViewModel

@Composable
fun GuideArticleScreen(
    articleId: String,
    onBackClick: () -> Unit,
    onRelatedClick: (String) -> Unit,
    onMeasureNowClick: () -> Unit
) {
    val viewModel: GuideArticleViewModel = koinViewModel()
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(articleId) {
        viewModel.initialize(articleId)
    }

    GuideArticleScreenContent(
        state = state,
        onBackClick = onBackClick,
        onRelatedClick = onRelatedClick,
        onMeasureNowClick = onMeasureNowClick
    )
}