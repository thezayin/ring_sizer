package com.dynasty.ringsizer.features.saved.presentation.savedsizes

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dynasty.ringsizer.features.saved.presentation.savedsizes.components.SavedSizesScreenContent
import org.koin.androidx.compose.koinViewModel

@Composable
fun SavedSizesScreen(
    onBackClick: () -> Unit,
    onSizeClick: (String) -> Unit,
    onPeopleClick: () -> Unit,
    onExportClick: (List<String>) -> Unit,
    onMeasureNowClick: () -> Unit
) {
    val viewModel: SavedSizesViewModel = koinViewModel()
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.onScreenShown()
    }

    SavedSizesScreenContent(
        state = state,
        onBackClick = onBackClick,
        onSizeClick = onSizeClick,
        onPeopleClick = onPeopleClick,
        onExportClick = onExportClick,
        onMeasureNowClick = onMeasureNowClick,
        onSearchToggle = viewModel::onSearchToggle,
        onSearchQueryChanged = viewModel::onSearchQueryChanged,
        onFilterSelected = viewModel::onFilterSelected,
        onSizeDeleted = viewModel::onSizeDeleted,
        onUndoDelete = viewModel::onUndoDelete,
        onSnackbarShown = viewModel::onSnackbarShown
    )
}