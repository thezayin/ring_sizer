package com.dynasty.ringsizer.features.saved.presentation.sizedetail.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.dynasty.ringsizer.R
import com.dynasty.ringsizer.core.common.sizing.BandWidth
import com.dynasty.ringsizer.core.common.sizing.Finger
import com.dynasty.ringsizer.core.common.sizing.Hand
import com.dynasty.ringsizer.core.common.sizing.MeasureMethod
import com.dynasty.ringsizer.core.common.sizing.SizeSystem
import com.dynasty.ringsizer.core.designsystem.components.SegmentedControl
import com.dynasty.ringsizer.features.saved.presentation.sizedetail.state.SizeDetailState

@Composable
fun SizeDetailScreenContent(
    state: SizeDetailState,
    onBackClick: () -> Unit,
    onSystemSelected: (SizeSystem) -> Unit,
    onEditClick: () -> Unit,
    onEditDismiss: () -> Unit,
    onEditNameChanged: (String) -> Unit,
    onEditPersonChanged: (String) -> Unit,
    onEditHandChanged: (Hand) -> Unit,
    onEditFingerChanged: (Finger) -> Unit,
    onEditBandWidthChanged: (BandWidth) -> Unit,
    onEditNoteChanged: (String) -> Unit,
    onEditSave: () -> Unit,
    onNewPersonDialogDismiss: () -> Unit,
    onNewPersonNameChanged: (String) -> Unit,
    onNewPersonConfirm: () -> Unit,
    onDeleteClick: () -> Unit,
    onDeleteDismiss: () -> Unit,
    onDeleteConfirm: () -> Unit,
    onUndoDelete: () -> Unit,
    onSnackbarShown: () -> Unit,
    onErrorDialogDismiss: () -> Unit,
    onMeasureAgainClick: (MeasureMethod) -> Unit,
    onShareClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val deletedMessage = stringResource(R.string.saved_sizes_deleted_snackbar)
    val undoLabel = stringResource(R.string.saved_sizes_undo)

    LaunchedEffect(state.showUndoSnackbar, state.deletedEntity) {
        if (state.showUndoSnackbar && state.deletedEntity != null) {
            val result = snackbarHostState.showSnackbar(
                message = deletedMessage,
                actionLabel = undoLabel,
                duration = SnackbarDuration.Long
            )
            if (result == SnackbarResult.ActionPerformed) {
                onUndoDelete()
            } else {
                onSnackbarShown()
            }
        }
    }

    if (state.showErrorDialog) {
        AlertDialog(
            onDismissRequest = onErrorDialogDismiss,
            title = { Text(text = stringResource(R.string.save_error_title)) },
            text = { Text(text = stringResource(R.string.save_error_body)) },
            confirmButton = {
                TextButton(onClick = onErrorDialogDismiss) {
                    Text(
                        text = stringResource(R.string.save_sheet_cancel),
                        color = MaterialTheme.colorScheme.onBackground,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        )
    }

    if (state.showDeleteDialog && state.size != null) {
        SizeDetailDeleteDialog(
            sizeName = state.size.name,
            onConfirm = onDeleteConfirm,
            onDismiss = onDeleteDismiss
        )
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { innerPadding ->
        val size = state.size
        val conversion = state.conversion
        if (!state.isInitialized || size == null || conversion == null) {
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            SizeDetailTopBar(
                title = size.name,
                onBackClick = onBackClick,
                onShareClick = onShareClick,
                onEditClick = onEditClick,
                onDeleteClick = onDeleteClick
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp)
            ) {
                SizeDetailHero(
                    conversion = conversion,
                    selectedSystem = state.selectedSystem
                )

                Spacer(modifier = Modifier.height(16.dp))

                SegmentedControl(
                    options = SizeSystem.entries.toList(),
                    selected = state.selectedSystem,
                    onSelect = onSystemSelected,
                    label = { stringResource(it.labelRes) }
                )

                SizeDetailDetails(
                    size = size,
                    personName = state.personName,
                    modifier = Modifier.padding(top = 16.dp)
                )
            }

            SizeDetailActions(
                onMeasureAgainClick = {
                    val method = runCatching { MeasureMethod.valueOf(size.method) }
                        .getOrDefault(MeasureMethod.MATCH_RING)
                    onMeasureAgainClick(method)
                },
                onShareClick = onShareClick,
                onDeleteClick = onDeleteClick,
                modifier = Modifier
                    .padding(horizontal = 24.dp)
                    .padding(bottom = 32.dp)
            )
        }
    }

    if (state.showEditSheet) {
        SizeDetailEditSheet(
            editSheet = state.editSheet,
            people = state.people,
            onNameChange = onEditNameChanged,
            onPersonChange = onEditPersonChanged,
            onHandChange = onEditHandChanged,
            onFingerChange = onEditFingerChanged,
            onBandWidthChange = onEditBandWidthChanged,
            onNoteChange = onEditNoteChanged,
            onSave = onEditSave,
            onDismiss = onEditDismiss,
            onNewPersonDialogDismiss = onNewPersonDialogDismiss,
            onNewPersonNameChange = onNewPersonNameChanged,
            onNewPersonConfirm = onNewPersonConfirm
        )
    }
}