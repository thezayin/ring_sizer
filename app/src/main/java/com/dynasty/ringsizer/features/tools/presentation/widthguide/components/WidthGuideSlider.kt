package com.dynasty.ringsizer.features.tools.presentation.widthguide.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.dynasty.ringsizer.R
import com.dynasty.ringsizer.core.designsystem.components.StepperCircleButton
import com.dynasty.ringsizer.features.tools.presentation.widthguide.state.WidthGuideState

@Composable
fun WidthGuideSlider(
    widthMm: Double,
    onWidthChanged: (Double) -> Unit,
    onStep: (Double) -> Unit,
    modifier: Modifier = Modifier
) {
    val ink = MaterialTheme.colorScheme.onBackground
    val accent = MaterialTheme.colorScheme.primary

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        StepperCircleButton(
            symbol = "−",
            contentDescription = stringResource(R.string.measure_decrease_cd),
            onClick = { onStep(-WidthGuideState.STEP_MM) }
        )
        @Suppress("DEPRECATION")
        Slider(
            value = widthMm.toFloat(),
            onValueChange = { newValue -> onWidthChanged(newValue.toDouble()) },
            valueRange = WidthGuideState.MIN_WIDTH_MM.toFloat()..
                    WidthGuideState.MAX_WIDTH_MM.toFloat(),
            colors = SliderDefaults.colors(
                thumbColor = ink,
                activeTrackColor = accent,
                inactiveTrackColor = MaterialTheme.colorScheme.outline
            ),
            modifier = Modifier.weight(1f)
        )
        StepperCircleButton(
            symbol = "+",
            contentDescription = stringResource(R.string.measure_increase_cd),
            onClick = { onStep(WidthGuideState.STEP_MM) }
        )
    }
}