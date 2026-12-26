package com.dynasty.ringsizer.features.settings.presentation.export.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.sp
import com.dynasty.ringsizer.R

@Composable
fun ExportCount(
    count: Int,
    modifier: Modifier = Modifier
) {
    val text = if (count == 1) {
        stringResource(R.string.export_count_singular)
    } else {
        stringResource(R.string.export_count_plural, count)
    }
    Text(
        text = text,
        fontSize = 15.sp,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = modifier
    )
}