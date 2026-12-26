package com.dynasty.ringsizer.features.settings.presentation.export.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dynasty.ringsizer.R
import com.dynasty.ringsizer.core.designsystem.components.HairlineDivider

@Composable
fun ExportToggles(
    includeNotes: Boolean,
    includeAccuracy: Boolean,
    onNotesToggle: (Boolean) -> Unit,
    onAccuracyToggle: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        HairlineDivider()
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = stringResource(R.string.export_include_notes),
                fontSize = 16.sp,
                color = MaterialTheme.colorScheme.onBackground
            )
            Switch(checked = includeNotes, onCheckedChange = onNotesToggle)
        }
        HairlineDivider()
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = stringResource(R.string.export_include_accuracy),
                fontSize = 16.sp,
                color = MaterialTheme.colorScheme.onBackground
            )
            Switch(checked = includeAccuracy, onCheckedChange = onAccuracyToggle)
        }
        HairlineDivider()
    }
}