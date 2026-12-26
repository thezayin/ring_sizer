package com.dynasty.ringsizer.features.settings.presentation.export.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.dynasty.ringsizer.R
import com.dynasty.ringsizer.core.designsystem.components.SegmentedControl
import com.dynasty.ringsizer.features.settings.presentation.export.state.ExportFormat

@Composable
fun ExportFormatTabs(
    selected: ExportFormat,
    onSelect: (ExportFormat) -> Unit,
    modifier: Modifier = Modifier
) {
    SegmentedControl(
        options = ExportFormat.entries.toList(),
        selected = selected,
        onSelect = onSelect,
        label = { format ->
            when (format) {
                ExportFormat.TEXT -> stringResource(R.string.export_format_text)
                ExportFormat.PDF -> stringResource(R.string.export_format_pdf)
                ExportFormat.CSV -> stringResource(R.string.export_format_csv)
            }
        },
        modifier = modifier
    )
}