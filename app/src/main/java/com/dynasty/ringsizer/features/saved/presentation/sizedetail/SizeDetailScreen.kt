package com.dynasty.ringsizer.features.saved.presentation.sizedetail

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dynasty.ringsizer.core.common.sizing.MeasureMethod
import com.dynasty.ringsizer.features.saved.presentation.sizedetail.components.SizeDetailScreenContent
import org.koin.androidx.compose.koinViewModel

@Composable
fun SizeDetailScreen(
    sizeId: String,
    onBackClick: () -> Unit,
    onMeasureAgainClick: (MeasureMethod) -> Unit,
    onShareClick: () -> Unit
) {
    val viewModel: SizeDetailViewModel = koinViewModel()
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(sizeId) {
        viewModel.initialize(sizeId)
    }

    LaunchedEffect(state.shouldNavigateBack) {
        if (state.shouldNavigateBack) {
            onBackClick()
            viewModel.onNavigateBackHandled()
        }
    }

    SizeDetailScreenContent(
        state = state,
        onBackClick = onBackClick,
        onSystemSelected = viewModel::onSystemSelected,
        onEditClick = viewModel::onEditClick,
        onEditDismiss = viewModel::onEditDismiss,
        onEditNameChanged = viewModel::onEditNameChanged,
        onEditPersonChanged = viewModel::onEditPersonChanged,
        onEditHandChanged = viewModel::onEditHandChanged,
        onEditFingerChanged = viewModel::onEditFingerChanged,
        onEditBandWidthChanged = viewModel::onEditBandWidthChanged,
        onEditNoteChanged = viewModel::onEditNoteChanged,
        onEditSave = viewModel::onEditSave,
        onNewPersonDialogDismiss = viewModel::onNewPersonDialogDismiss,
        onNewPersonNameChanged = viewModel::onNewPersonNameChanged,
        onNewPersonConfirm = viewModel::onNewPersonConfirm,
        onDeleteClick = viewModel::onDeleteClick,
        onDeleteDismiss = viewModel::onDeleteDismiss,
        onDeleteConfirm = viewModel::onDeleteConfirm,
        onUndoDelete = viewModel::onUndoDelete,
        onSnackbarShown = viewModel::onSnackbarShown,
        onErrorDialogDismiss = viewModel::onErrorDialogDismiss,
        onMeasureAgainClick = onMeasureAgainClick,
        onShareClick = onShareClick
    )
}