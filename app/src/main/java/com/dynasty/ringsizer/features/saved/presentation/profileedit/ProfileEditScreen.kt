package com.dynasty.ringsizer.features.saved.presentation.profileedit

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dynasty.ringsizer.features.saved.presentation.profileedit.components.ProfileEditScreenContent
import org.koin.androidx.compose.koinViewModel

@Composable
fun ProfileEditScreen(
    personId: String?,
    onBackClick: () -> Unit
) {
    val viewModel: ProfileEditViewModel = koinViewModel()
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(personId) {
        viewModel.initialize(personId)
    }

    LaunchedEffect(state.shouldNavigateBack) {
        if (state.shouldNavigateBack) {
            onBackClick()
            viewModel.onNavigateBackHandled()
        }
    }

    ProfileEditScreenContent(
        state = state,
        onBackClick = onBackClick,
        onNameChanged = viewModel::onNameChanged,
        onNoteChanged = viewModel::onNoteChanged,
        onSaveClick = viewModel::onSaveClick,
        onDeleteClick = viewModel::onDeleteClick,
        onDeleteDismiss = viewModel::onDeleteDismiss,
        onDeleteConfirm = viewModel::onDeleteConfirm,
        onErrorDialogDismiss = viewModel::onErrorDialogDismiss
    )
}