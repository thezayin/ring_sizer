package com.dynasty.ringsizer.features.result.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dynasty.ringsizer.R
import com.dynasty.ringsizer.core.common.sizing.MeasureMethod
import com.dynasty.ringsizer.core.designsystem.theme.ringSizerColors

@Composable
fun ResultDetailRows(
    diameterMm: Double,
    circumferenceMm: Double,
    method: MeasureMethod,
    isCalibrated: Boolean,
    accuracyMm: Double,
    modifier: Modifier = Modifier
) {
    val extended = MaterialTheme.ringSizerColors
    val locale = LocalLocale.current.platformLocale

    val diameterStr = String.format(locale, "%.1f", diameterMm)
    val circumferenceStr = String.format(locale, "%.1f", circumferenceMm)
    val accuracyStr = String.format(locale, "%.1f", accuracyMm)

    val accContainer = if (isCalibrated) {
        extended.emeraldSoft
    } else {
        MaterialTheme.colorScheme.surface
    }
    val accLabelColor = if (isCalibrated) {
        extended.emerald
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }
    val accValueColor = if (isCalibrated) {
        extended.emerald
    } else {
        MaterialTheme.colorScheme.onBackground
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SpecCard(
                label = stringResource(R.string.result_detail_diameter),
                value = stringResource(R.string.result_diameter_fmt, diameterStr),
                containerColor = extended.card,
                borderColor = MaterialTheme.colorScheme.outline,
                labelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                valueColor = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.weight(1f)
            )
            SpecCard(
                label = stringResource(R.string.result_detail_circumference),
                value = stringResource(R.string.result_circumference_fmt, circumferenceStr),
                containerColor = extended.card,
                borderColor = MaterialTheme.colorScheme.outline,
                labelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                valueColor = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.weight(1f)
            )
            SpecCard(
                label = stringResource(R.string.result_detail_accuracy),
                value = "±$accuracyStr mm",
                containerColor = accContainer,
                borderColor = if (isCalibrated) Color.Transparent else MaterialTheme.colorScheme.outline,
                labelColor = accLabelColor,
                valueColor = accValueColor,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "${stringResource(R.string.result_detail_method)}: ${stringResource(method.labelRes)}",
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun SpecCard(
    label: String,
    value: String,
    containerColor: Color,
    borderColor: Color,
    labelColor: Color,
    valueColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = containerColor,
        border = BorderStroke(1.dp, borderColor)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 11.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(
                text = label,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                color = labelColor,
                maxLines = 1
            )
            Text(
                text = value,
                fontSize = 14.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = valueColor,
                maxLines = 1
            )
        }
    }
}