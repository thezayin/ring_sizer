package com.dynasty.ringsizer.features.calibration.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dynasty.ringsizer.core.common.sizing.CalibrationReference
import com.dynasty.ringsizer.core.designsystem.theme.ringSizerColors

@Composable
fun CalibrationReferenceChipRow(
    selected: CalibrationReference,
    onSelect: (CalibrationReference) -> Unit,
    modifier: Modifier = Modifier
) {
    val extended = MaterialTheme.ringSizerColors

    Row(
        modifier = modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        CalibrationReference.entries.forEach { reference ->
            val isSelected = reference == selected
            val bgColor = if (isSelected) {
                extended.goldSoft
            } else {
                extended.card
            }
            val textColor = if (isSelected) {
                extended.goldDeep
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            }
            val border = if (isSelected) {
                BorderStroke(1.2.dp, extended.gold)
            } else {
                BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            }

            Surface(
                onClick = { onSelect(reference) },
                shape = RoundedCornerShape(100.dp),
                color = bgColor,
                border = border
            ) {
                Text(
                    text = stringResource(reference.labelRes),
                    color = textColor,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp)
                )
            }
        }
    }
}