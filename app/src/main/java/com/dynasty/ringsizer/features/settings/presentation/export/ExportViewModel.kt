package com.dynasty.ringsizer.features.settings.presentation.export

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dynasty.ringsizer.core.analytics.domain.model.AnalyticsEvent
import com.dynasty.ringsizer.core.analytics.domain.repository.Analytics
import com.dynasty.ringsizer.core.common.export.InlineResultData
import com.dynasty.ringsizer.features.settings.data.export.ExportItemBuilder
import com.dynasty.ringsizer.features.settings.domain.export.ExportFormatter
import com.dynasty.ringsizer.features.settings.presentation.export.event.ExportEvents
import com.dynasty.ringsizer.features.settings.presentation.export.state.ExportFormat
import com.dynasty.ringsizer.features.settings.presentation.export.state.ExportState
import com.dynasty.ringsizer.features.settings.presentation.export.state.PendingSaveFile
import com.dynasty.ringsizer.features.settings.presentation.export.state.PendingShare
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import timber.log.Timber
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ExportViewModel(
    private val exportItemBuilder: ExportItemBuilder,
    private val analytics: Analytics
) : ViewModel() {

    private val _uiState = MutableStateFlow(ExportState())
    val uiState = _uiState.asStateFlow()

    private fun handleEvent(event: ExportEvents) {
        when (event) {
            is ExportEvents.FormatSelected -> handleFormatSelected(event.format)
            is ExportEvents.IncludeNotesToggled -> _uiState.update {
                it.copy(includeNotes = event.enabled)
            }
            is ExportEvents.IncludeAccuracyToggled -> _uiState.update {
                it.copy(includeAccuracy = event.enabled)
            }
            ExportEvents.ShareClick -> handleShareClick()
            ExportEvents.SaveToFileClick -> handleSaveToFileClick()
            ExportEvents.PendingShareHandled -> _uiState.update {
                it.copy(pendingShare = null)
            }
            ExportEvents.PendingSaveFileHandled -> _uiState.update {
                it.copy(pendingSaveFile = null)
            }
            is ExportEvents.SaveFileCompleted -> handleSaveFileCompleted(event.success)
            ExportEvents.SavedSnackbarShown -> _uiState.update {
                it.copy(showSavedSnackbar = false)
            }
            ExportEvents.ErrorDialogDismiss -> _uiState.update {
                it.copy(showErrorDialog = false)
            }
        }
    }

    fun initialize(sizeIds: List<String>, inline: InlineResultData?) {
        if (_uiState.value.isInitialized) return

        viewModelScope.launch {
            val items = try {
                if (inline != null) {
                    exportItemBuilder.fromInline(inline)
                } else {
                    exportItemBuilder.fromSavedIds(sizeIds)
                }
            } catch (e: Exception) {
                Timber.tag("ExportVM").e(e, "Failed to build export items")
                emptyList()
            }

            _uiState.update {
                it.copy(isInitialized = true, items = items)
            }
            analytics.logEvent(AnalyticsEvent.ScreenView("export"))
        }
    }

    fun onFormatSelected(format: ExportFormat) =
        handleEvent(ExportEvents.FormatSelected(format))

    fun onIncludeNotesToggled(enabled: Boolean) =
        handleEvent(ExportEvents.IncludeNotesToggled(enabled))

    fun onIncludeAccuracyToggled(enabled: Boolean) =
        handleEvent(ExportEvents.IncludeAccuracyToggled(enabled))

    fun onShareClick() = handleEvent(ExportEvents.ShareClick)

    fun onSaveToFileClick() = handleEvent(ExportEvents.SaveToFileClick)

    fun onPendingShareHandled() = handleEvent(ExportEvents.PendingShareHandled)

    fun onPendingSaveFileHandled() = handleEvent(ExportEvents.PendingSaveFileHandled)

    fun onSaveFileCompleted(success: Boolean) =
        handleEvent(ExportEvents.SaveFileCompleted(success))

    fun onSavedSnackbarShown() = handleEvent(ExportEvents.SavedSnackbarShown)

    fun onErrorDialogDismiss() = handleEvent(ExportEvents.ErrorDialogDismiss)

    private fun handleFormatSelected(format: ExportFormat) {
        val state = _uiState.value
        if (state.format == format) return

        analytics.logEvent(
            AnalyticsEvent.ExportFormatSelected(
                format = format.name.lowercase(),
                count = state.count
            )
        )
        _uiState.update { it.copy(format = format) }
    }

    private fun handleShareClick() {
        val state = _uiState.value
        if (!state.canExport) return

        _uiState.update { it.copy(isPreparing = true) }

        viewModelScope.launch {
            try {
                val pending = withContext(Dispatchers.IO) {
                    buildPendingShare(state)
                }
                analytics.logEvent(
                    AnalyticsEvent.ExportShared(
                        format = state.format.name.lowercase(),
                        includeNotes = state.includeNotes,
                        includeAccuracy = state.includeAccuracy,
                        count = state.count
                    )
                )
                _uiState.update {
                    it.copy(isPreparing = false, pendingShare = pending)
                }
            } catch (e: Exception) {
                Timber.tag("ExportVM").e(e, "Failed to prepare share")
                analytics.logEvent(
                    AnalyticsEvent.ExportFailed(
                        format = state.format.name.lowercase(),
                        reason = e.message ?: "unknown"
                    )
                )
                _uiState.update {
                    it.copy(isPreparing = false, showErrorDialog = true)
                }
            }
        }
    }

    private fun handleSaveToFileClick() {
        val state = _uiState.value
        if (!state.canExport) return

        _uiState.update { it.copy(isPreparing = true) }

        viewModelScope.launch {
            try {
                val pending = withContext(Dispatchers.IO) {
                    buildPendingSave(state)
                }
                _uiState.update {
                    it.copy(isPreparing = false, pendingSaveFile = pending)
                }
            } catch (e: Exception) {
                Timber.tag("ExportVM").e(e, "Failed to prepare save")
                analytics.logEvent(
                    AnalyticsEvent.ExportFailed(
                        format = state.format.name.lowercase(),
                        reason = e.message ?: "unknown"
                    )
                )
                _uiState.update {
                    it.copy(isPreparing = false, showErrorDialog = true)
                }
            }
        }
    }

    private fun handleSaveFileCompleted(success: Boolean) {
        val pending = _uiState.value.pendingSaveFile
        if (success && pending != null) {
            analytics.logEvent(
                AnalyticsEvent.ExportSavedToFile(
                    format = pending.format.name.lowercase(),
                    includeNotes = pending.includeNotes,
                    includeAccuracy = pending.includeAccuracy,
                    count = pending.count
                )
            )
            _uiState.update {
                it.copy(
                    pendingSaveFile = null,
                    showSavedSnackbar = true
                )
            }
        } else {
            val format = pending?.format?.name?.lowercase() ?: "unknown"
            analytics.logEvent(
                AnalyticsEvent.ExportFailed(
                    format = format,
                    reason = "write_failed"
                )
            )
            _uiState.update {
                it.copy(
                    pendingSaveFile = null,
                    showErrorDialog = true
                )
            }
        }
    }

    private fun buildPendingShare(state: ExportState): PendingShare {
        return when (state.format) {
            ExportFormat.TEXT -> PendingShare(
                mimeType = state.format.mimeType,
                text = ExportFormatter.toText(
                    state.items, state.includeNotes, state.includeAccuracy
                ),
                bytes = null,
                filename = null,
                format = state.format,
                includeNotes = state.includeNotes,
                includeAccuracy = state.includeAccuracy,
                count = state.count
            )
            ExportFormat.PDF -> PendingShare(
                mimeType = state.format.mimeType,
                text = null,
                bytes = ExportFormatter.toPdf(
                    state.items, state.includeNotes, state.includeAccuracy
                ),
                filename = buildFilename(state.format.extension),
                format = state.format,
                includeNotes = state.includeNotes,
                includeAccuracy = state.includeAccuracy,
                count = state.count
            )
            ExportFormat.CSV -> PendingShare(
                mimeType = state.format.mimeType,
                text = null,
                bytes = ExportFormatter.toCsv(
                    state.items, state.includeNotes, state.includeAccuracy
                ).toByteArray(),
                filename = buildFilename(state.format.extension),
                format = state.format,
                includeNotes = state.includeNotes,
                includeAccuracy = state.includeAccuracy,
                count = state.count
            )
        }
    }

    private fun buildPendingSave(state: ExportState): PendingSaveFile {
        val filename = buildFilename(state.format.extension)
        val bytes = when (state.format) {
            ExportFormat.TEXT -> ExportFormatter.toText(
                state.items, state.includeNotes, state.includeAccuracy
            ).toByteArray()
            ExportFormat.PDF -> ExportFormatter.toPdf(
                state.items, state.includeNotes, state.includeAccuracy
            )
            ExportFormat.CSV -> ExportFormatter.toCsv(
                state.items, state.includeNotes, state.includeAccuracy
            ).toByteArray()
        }
        return PendingSaveFile(
            filename = filename,
            mimeType = state.format.mimeType,
            bytes = bytes,
            format = state.format,
            includeNotes = state.includeNotes,
            includeAccuracy = state.includeAccuracy,
            count = state.count
        )
    }

    private fun buildFilename(extension: String): String {
        val date = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        return "ring-sizes-$date.$extension"
    }
}