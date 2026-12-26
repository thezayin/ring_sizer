package com.dynasty.ringsizer.features.tools.presentation.converter.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dynasty.ringsizer.R
import com.dynasty.ringsizer.core.designsystem.components.StepperCircleButton

@Composable
fun ConverterStepper(
    label: String,
    caption: String?,
    onDecrease: () -> Unit,
    onIncrease: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        StepperCircleButton(
            symbol = "−",
            contentDescription = stringResource(R.string.measure_decrease_cd),
            onClick = onDecrease
        )

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = label,
                fontSize = 72.sp,
                lineHeight = 76.sp,
                fontWeight = FontWeight.Light,
                letterSpacing = (-2.5).sp,
                color = MaterialTheme.colorScheme.onBackground
            )
            if (caption != null) {
                Text(
                    text = caption,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        StepperCircleButton(
            symbol = "+",
            contentDescription = stringResource(R.string.measure_increase_cd),
            onClick = onIncrease
        )
    }
}