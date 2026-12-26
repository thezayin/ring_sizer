package com.dynasty.ringsizer.features.tools.presentation.converter.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope          // ← add this
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dynasty.ringsizer.R
import com.dynasty.ringsizer.core.common.sizing.RingSizeConversion
import com.dynasty.ringsizer.core.common.sizing.RingSizeTable
import com.dynasty.ringsizer.core.common.sizing.RingSizingMath
import com.dynasty.ringsizer.core.designsystem.components.HairlineDivider

@Composable
fun ConverterFullChartDialog(
    onDismiss: () -> Unit
) {
    val rows = remember { buildChartRows() }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = stringResource(R.string.converter_full_chart_title)) },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp)
                ) {
                    ChartCell(stringResource(R.string.size_system_us), bold = true)
                    ChartCell(stringResource(R.string.size_system_uk), bold = true)
                    ChartCell(stringResource(R.string.size_system_eu), bold = true)
                    ChartCell(stringResource(R.string.size_system_jp), bold = true)
                }
                HairlineDivider()
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 380.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    rows.forEach { c ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp)
                        ) {
                            ChartCell(c.usLabel)
                            ChartCell(c.ukLabel)
                            ChartCell(c.euLabel)
                            ChartCell(c.jpLabel)
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = stringResource(R.string.calibration_error_dismiss),
                    color = MaterialTheme.colorScheme.onBackground,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    )
}

@Composable
private fun RowScope.ChartCell(
    text: String,
    bold: Boolean = false
) {
    Text(
        text = text,
        fontSize = 13.sp,
        fontWeight = if (bold) FontWeight.Medium else FontWeight.Normal,
        color = if (bold) MaterialTheme.colorScheme.onSurfaceVariant
        else MaterialTheme.colorScheme.onBackground,
        textAlign = TextAlign.Center,
        modifier = Modifier.weight(1f)
    )
}

private fun buildChartRows(): List<RingSizeConversion> {
    val count = ((RingSizeTable.MAX_US - RingSizeTable.MIN_US) / RingSizeTable.STEP_US)
        .toInt() + 1
    return (0 until count).map { i ->
        val us = RingSizeTable.MIN_US + i * RingSizeTable.STEP_US
        RingSizingMath.convertFromUs(us)
    }
}