package com.dynasty.ringsizer.features.settings.presentation.export.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dynasty.ringsizer.R
import com.dynasty.ringsizer.core.designsystem.components.AppTopBar
import com.dynasty.ringsizer.core.designsystem.components.GhostButton
import com.dynasty.ringsizer.core.designsystem.components.PrimaryButton
import com.dynasty.ringsizer.core.designsystem.components.SegmentedControl
import com.dynasty.ringsizer.core.designsystem.theme.ringSizerColors
import com.dynasty.ringsizer.features.settings.presentation.settings.components.SettingsSwitchRow

enum class ExportFormatOption(val label: String) {
    CSV("CSV"),
    PDF("PDF"),
    TEXT("Text")
}

@Composable
fun ExportScreenContent(
    selectedFormat: ExportFormatOption,
    includeNotes: Boolean,
    includeAccuracy: Boolean,
    enablePdfExport: Boolean = true,
    isExporting: Boolean,
    onBackClick: () -> Unit,
    onFormatSelected: (ExportFormatOption) -> Unit,
    onIncludeNotesChanged: (Boolean) -> Unit,
    onIncludeAccuracyChanged: (Boolean) -> Unit,
    onShareClick: () -> Unit,
    onSaveToFileClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val extended = MaterialTheme.ringSizerColors
    val availableFormats = if (enablePdfExport) {
        ExportFormatOption.entries.toList()
    } else {
        listOf(ExportFormatOption.CSV, ExportFormatOption.TEXT)
    }

    Surface(
        modifier = modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 22.dp)
                .padding(bottom = 24.dp)
        ) {
            AppTopBar(
                title = stringResource(R.string.export_title),
                onBackClick = onBackClick
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(top = 12.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = extended.card,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.export_format_label),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        SegmentedControl(
                            options = availableFormats,
                            selected = if (selectedFormat in availableFormats) {
                                selectedFormat
                            } else {
                                availableFormats.first()
                            },
                            onSelect = onFormatSelected,
                            label = { it.label }
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = extended.card,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 4.dp)
                    ) {
                        SettingsSwitchRow(
                            title = stringResource(R.string.export_include_notes),
                            checked = includeNotes,
                            onCheckedChange = onIncludeNotesChanged,
                            showBottomDivider = true
                        )
                        SettingsSwitchRow(
                            title = stringResource(R.string.export_include_accuracy),
                            checked = includeAccuracy,
                            onCheckedChange = onIncludeAccuracyChanged,
                            showBottomDivider = false
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                GhostButton(
                    text = stringResource(R.string.export_save_file),
                    enabled = !isExporting,
                    onClick = onSaveToFileClick,
                    modifier = Modifier.weight(1f)
                )
                PrimaryButton(
                    text = stringResource(R.string.export_share),
                    enabled = !isExporting,
                    onClick = onShareClick,
                    modifier = Modifier.weight(1.2f)
                )
            }
        }
    }
}