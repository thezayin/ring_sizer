package com.dynasty.ringsizer.features.result.presentation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dynasty.ringsizer.core.common.export.InlineResultData
import com.dynasty.ringsizer.core.common.sizing.MeasureMethod
import com.dynasty.ringsizer.features.result.presentation.components.ResultScreenContent
import org.koin.androidx.compose.koinViewModel

@Composable
fun ResultScreen(
    diameterMm: Double,
    isCalibrated: Boolean,
    method: MeasureMethod,
    onCloseClick: () -> Unit,
    onShareClick: (InlineResultData) -> Unit,
    onSnackbarViewClick: (String) -> Unit
) {
    val viewModel: ResultViewModel = koinViewModel()
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.initialize(diameterMm, isCalibrated, method)
    }

    ResultScreenContent(
        state = state,
        onCloseClick = onCloseClick,
        onSystemSelected = viewModel::onSystemSelected,
        onBandWidthSelected = viewModel::onBandWidthSelected,
        onSaveClick = viewModel::onSaveClick,
        onShareClick = onShareClick,
        onSavedSnackbarShown = viewModel::onSavedSnackbarShown,
        onSaveSheetDismiss = viewModel::onSaveSheetDismiss,
        onSaveSheetNameChanged = viewModel::onSaveSheetNameChanged,
        onSaveSheetPersonChanged = viewModel::onSaveSheetPersonChanged,
        onSaveSheetHandChanged = viewModel::onSaveSheetHandChanged,
        onSaveSheetFingerChanged = viewModel::onSaveSheetFingerChanged,
        onSaveSheetNoteChanged = viewModel::onSaveSheetNoteChanged,
        onSaveSheetConfirm = viewModel::onSaveSheetConfirm,
        onReplaceConfirm = viewModel::onReplaceConfirm,
        onReplaceKeepBoth = viewModel::onReplaceKeepBoth,
        onNewPersonDialogDismiss = viewModel::onNewPersonDialogDismiss,
        onNewPersonNameChanged = viewModel::onNewPersonNameChanged,
        onNewPersonConfirm = viewModel::onNewPersonConfirm,
        onErrorDialogDismiss = viewModel::onErrorDialogDismiss,
        onSnackbarViewClick = onSnackbarViewClick
    )
}