package com.dynasty.ringsizer.features.settings.presentation.export.state

enum class ExportFormat(val mimeType: String, val extension: String) {
    TEXT("text/plain", "txt"),
    PDF("application/pdf", "pdf"),
    CSV("text/csv", "csv")
}