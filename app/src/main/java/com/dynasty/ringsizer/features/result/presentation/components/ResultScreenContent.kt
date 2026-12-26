package com.dynasty.ringsizer.features.result.presentation.components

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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.dynasty.ringsizer.R
import com.dynasty.ringsizer.core.common.export.InlineResultData
import com.dynasty.ringsizer.core.common.sizing.BandWidth
import com.dynasty.ringsizer.core.common.sizing.Finger
import com.dynasty.ringsizer.core.common.sizing.Hand
import com.dynasty.ringsizer.core.common.sizing.SizeSystem
import com.dynasty.ringsizer.core.designsystem.components.SegmentedControl
import com.dynasty.ringsizer.core.designsystem.theme.ringSizerColors
import com.dynasty.ringsizer.features.result.presentation.state.ResultState

@Composable
fun ResultScreenContent(
    state: ResultState,
    onCloseClick: () -> Unit,
    onSystemSelected: (SizeSystem) -> Unit,
    onBandWidthSelected: (BandWidth) -> Unit,
    onSaveClick: () -> Unit,
    onShareClick: (InlineResultData) -> Unit,
    onSavedSnackbarShown: () -> Unit,
    onSaveSheetDismiss: () -> Unit,
    onSaveSheetNameChanged: (String) -> Unit,
    onSaveSheetPersonChanged: (String) -> Unit,
    onSaveSheetHandChanged: (Hand) -> Unit,
    onSaveSheetFingerChanged: (Finger) -> Unit,
    onSaveSheetNoteChanged: (String) -> Unit,
    onSaveSheetConfirm: () -> Unit,
    onNewPersonDialogDismiss: () -> Unit,
    onNewPersonNameChanged: (String) -> Unit,
    onNewPersonConfirm: () -> Unit,
    onErrorDialogDismiss: () -> Unit,
    onSnackbarViewClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val savedMessage = stringResource(R.string.result_saved_snackbar)
    val viewLabel = stringResource(R.string.result_saved_snackbar_view)

    LaunchedEffect(state.showSavedSnackbar) {
        if (state.showSavedSnackbar) {
            val result = snackbarHostState.showSnackbar(
                message = savedMessage,
                actionLabel = viewLabel,
                duration = SnackbarDuration.Short
            )
            onSavedSnackbarShown()
            if (result == SnackbarResult.ActionPerformed) {
                state.savedSizeId?.let(onSnackbarViewClick)
            }
        }
    }

    if (state.showErrorDialog) {
        AlertDialog(
            onDismissRequest = onErrorDialogDismiss,
            containerColor = MaterialTheme.ringSizerColors.card,
            title = { Text(text = stringResource(R.string.save_error_title)) },
            text = { Text(text = stringResource(R.string.save_error_body)) },
            confirmButton = {
                TextButton(onClick = onErrorDialogDismiss) {
                    Text(
                        text = stringResource(R.string.save_sheet_cancel),
                        color = MaterialTheme.colorScheme.onBackground,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        )
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { innerPadding ->
        if (!state.isInitialized) return@Scaffold
        val conversion = state.conversion ?: return@Scaffold

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            ResultTopBar(onCloseClick = onCloseClick)

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 22.dp)
            ) {
                ResultHero(
                    conversion = conversion,
                    selectedSystem = state.selectedSystem,
                    likelyRange = state.likelyRange
                )

                Spacer(modifier = Modifier.height(10.dp))

                SegmentedControl(
                    options = SizeSystem.entries.toList(),
                    selected = state.selectedSystem,
                    onSelect = onSystemSelected,
                    label = { stringResource(it.labelRes) }
                )

                Spacer(modifier = Modifier.height(10.dp))

                ResultAlsoInLine(
                    conversion = conversion,
                    selectedSystem = state.selectedSystem
                )

                Spacer(modifier = Modifier.height(14.dp))

                ResultDetailRows(
                    diameterMm = state.diameterMm,
                    circumferenceMm = conversion.circumferenceMm,
                    method = state.method,
                    isCalibrated = state.isCalibrated,
                    accuracyMm = state.accuracyMm
                )

                Spacer(modifier = Modifier.height(14.dp))

                ResultBandWidthSection(
                    bandWidth = state.bandWidth,
                    adviceUs = state.bandWidthAdviceUs,
                    onBandWidthSelected = onBandWidthSelected
                )

                Spacer(modifier = Modifier.height(14.dp))

                ResultNote()

                Spacer(modifier = Modifier.height(16.dp))
            }

            ResultActions(
                isSaved = state.isSaved,
                isSaving = state.isSaving,
                onShareClick = {
                    onShareClick(
                        InlineResultData(
                            diameterMm = state.diameterMm,
                            isCalibrated = state.isCalibrated,
                            method = state.method,
                            accuracyMm = state.accuracyMm,
                            bandWidth = state.bandWidth
                        )
                    )
                },
                onSaveClick = onSaveClick,
                modifier = Modifier
                    .padding(horizontal = 22.dp)
                    .padding(bottom = 24.dp)
            )
        }
    }

    if (state.showSaveSheet) {
        ResultSaveSheet(
            state = state,
            onNameChange = onSaveSheetNameChanged,
            onPersonChange = onSaveSheetPersonChanged,
            onHandChange = onSaveSheetHandChanged,
            onFingerChange = onSaveSheetFingerChanged,
            onNoteChange = onSaveSheetNoteChanged,
            onConfirm = onSaveSheetConfirm,
            onDismiss = onSaveSheetDismiss
        )
    }

    if (state.showNewPersonDialog) {
        ResultNewPersonDialog(
            name = state.newPersonName,
            error = state.newPersonError,
            onNameChange = onNewPersonNameChanged,
            onConfirm = onNewPersonConfirm,
            onDismiss = onNewPersonDialogDismiss
        )
    }
}