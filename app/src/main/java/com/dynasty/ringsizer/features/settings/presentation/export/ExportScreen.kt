package com.dynasty.ringsizer.features.settings.presentation.export

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.FileProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dynasty.ringsizer.core.common.export.InlineResultData
import com.dynasty.ringsizer.core.remoteconfig.domain.repository.RemoteConfig
import com.dynasty.ringsizer.features.settings.presentation.export.components.ExportFormatOption
import com.dynasty.ringsizer.features.settings.presentation.export.components.ExportScreenContent
import com.dynasty.ringsizer.features.settings.presentation.export.state.ExportFormat
import org.koin.androidx.compose.koinViewModel
import org.koin.compose.koinInject
import timber.log.Timber
import java.io.File

@Composable
fun ExportScreen(
    sizeIds: List<String>,
    inlineResult: InlineResultData?,
    onBackClick: () -> Unit
) {
    val viewModel: ExportViewModel = koinViewModel()
    val remoteConfig: RemoteConfig = koinInject()
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val remoteValues by remoteConfig.values.collectAsStateWithLifecycle()
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        viewModel.initialize(sizeIds, inlineResult)
    }

    LaunchedEffect(remoteValues.enablePdfExport, state.format) {
        if (!remoteValues.enablePdfExport && state.format == ExportFormat.PDF) {
            viewModel.onFormatSelected(ExportFormat.TEXT)
        }
    }

    val saveFileLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("*/*")
    ) { uri ->
        val pending = state.pendingSaveFile
        if (uri != null && pending != null) {
            val success = try {
                context.contentResolver.openOutputStream(uri)?.use { os ->
                    os.write(pending.bytes)
                    true
                } ?: false
            } catch (e: Exception) {
                Timber.tag("ExportScreen").e(e, "Failed to write file")
                false
            }
            viewModel.onSaveFileCompleted(success)
        } else {
            viewModel.onPendingSaveFileHandled()
        }
    }

    LaunchedEffect(state.pendingShare) {
        val pending = state.pendingShare ?: return@LaunchedEffect
        try {
            val intent = if (pending.text != null) {
                Intent(Intent.ACTION_SEND).apply {
                    type = pending.mimeType
                    putExtra(Intent.EXTRA_TEXT, pending.text)
                }
            } else if (pending.bytes != null && pending.filename != null) {
                val file = File(context.cacheDir, pending.filename)
                file.writeBytes(pending.bytes)
                val uri = FileProvider.getUriForFile(
                    context,
                    "${context.packageName}.fileprovider",
                    file
                )
                Intent(Intent.ACTION_SEND).apply {
                    type = pending.mimeType
                    putExtra(Intent.EXTRA_STREAM, uri)
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
            } else {
                null
            }

            if (intent != null) {
                context.startActivity(Intent.createChooser(intent, null))
            }
        } catch (e: Exception) {
            Timber.tag("ExportScreen").e(e, "Failed to launch share intent")
        }
        viewModel.onPendingShareHandled()
    }

    LaunchedEffect(state.pendingSaveFile) {
        val pending = state.pendingSaveFile ?: return@LaunchedEffect
        saveFileLauncher.launch(pending.filename)
    }

    val selectedOption = when (state.format) {
        ExportFormat.CSV -> ExportFormatOption.CSV
        ExportFormat.PDF -> ExportFormatOption.PDF
        ExportFormat.TEXT -> ExportFormatOption.TEXT
    }

    ExportScreenContent(
        selectedFormat = selectedOption,
        includeNotes = state.includeNotes,
        includeAccuracy = state.includeAccuracy,
        enablePdfExport = remoteValues.enablePdfExport,
        isExporting = state.isPreparing,
        onBackClick = onBackClick,
        onFormatSelected = { option ->
            val mapped = when (option) {
                ExportFormatOption.CSV -> ExportFormat.CSV
                ExportFormatOption.PDF -> ExportFormat.PDF
                ExportFormatOption.TEXT -> ExportFormat.TEXT
            }
            viewModel.onFormatSelected(mapped)
        },
        onIncludeNotesChanged = viewModel::onIncludeNotesToggled,
        onIncludeAccuracyChanged = viewModel::onIncludeAccuracyToggled,
        onShareClick = viewModel::onShareClick,
        onSaveToFileClick = viewModel::onSaveToFileClick
    )
}