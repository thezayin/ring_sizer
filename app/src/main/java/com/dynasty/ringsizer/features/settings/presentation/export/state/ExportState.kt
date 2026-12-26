package com.dynasty.ringsizer.features.settings.presentation.export.state

import com.dynasty.ringsizer.features.settings.domain.export.ExportItem

data class ExportState(
    val isInitialized: Boolean = false,
    val items: List<ExportItem> = emptyList(),
    val format: ExportFormat = ExportFormat.TEXT,
    val includeNotes: Boolean = true,
    val includeAccuracy: Boolean = true,
    val isPreparing: Boolean = false,
    val showErrorDialog: Boolean = false,
    val showSavedSnackbar: Boolean = false,
    val pendingShare: PendingShare? = null,
    val pendingSaveFile: PendingSaveFile? = null
) {
    val count: Int
        get() = items.size

    val canExport: Boolean
        get() = items.isNotEmpty() && !isPreparing
}

data class PendingShare(
    val mimeType: String,
    val text: String?,
    val bytes: ByteArray?,
    val filename: String?,
    val format: ExportFormat,
    val includeNotes: Boolean,
    val includeAccuracy: Boolean,
    val count: Int
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is PendingShare) return false
        return mimeType == other.mimeType &&
                text == other.text &&
                filename == other.filename &&
                format == other.format &&
                includeNotes == other.includeNotes &&
                includeAccuracy == other.includeAccuracy &&
                count == other.count &&
                bytes.contentEquals(other.bytes)
    }

    override fun hashCode(): Int {
        var result = mimeType.hashCode()
        result = 31 * result + (text?.hashCode() ?: 0)
        result = 31 * result + bytes.contentHashCode()
        result = 31 * result + (filename?.hashCode() ?: 0)
        result = 31 * result + format.hashCode()
        result = 31 * result + includeNotes.hashCode()
        result = 31 * result + includeAccuracy.hashCode()
        result = 31 * result + count
        return result
    }
}

data class PendingSaveFile(
    val filename: String,
    val mimeType: String,
    val bytes: ByteArray,
    val format: ExportFormat,
    val includeNotes: Boolean,
    val includeAccuracy: Boolean,
    val count: Int
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is PendingSaveFile) return false
        return filename == other.filename &&
                mimeType == other.mimeType &&
                format == other.format &&
                includeNotes == other.includeNotes &&
                includeAccuracy == other.includeAccuracy &&
                count == other.count &&
                bytes.contentEquals(other.bytes)
    }

    override fun hashCode(): Int {
        var result = filename.hashCode()
        result = 31 * result + mimeType.hashCode()
        result = 31 * result + bytes.contentHashCode()
        result = 31 * result + format.hashCode()
        result = 31 * result + includeNotes.hashCode()
        result = 31 * result + includeAccuracy.hashCode()
        result = 31 * result + count
        return result
    }
}