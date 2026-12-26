package com.dynasty.ringsizer.features.settings.presentation.export.event

import com.dynasty.ringsizer.features.settings.presentation.export.state.ExportFormat

sealed interface ExportEvents {
    data class FormatSelected(val format: ExportFormat) : ExportEvents
    data class IncludeNotesToggled(val enabled: Boolean) : ExportEvents
    data class IncludeAccuracyToggled(val enabled: Boolean) : ExportEvents
    data object ShareClick : ExportEvents
    data object SaveToFileClick : ExportEvents
    data object PendingShareHandled : ExportEvents
    data object PendingSaveFileHandled : ExportEvents
    data class SaveFileCompleted(val success: Boolean) : ExportEvents
    data object SavedSnackbarShown : ExportEvents
    data object ErrorDialogDismiss : ExportEvents
}