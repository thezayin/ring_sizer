package com.dynasty.ringsizer.features.tools.presentation.converter.components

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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dynasty.ringsizer.R
import com.dynasty.ringsizer.core.common.sizing.RingSizeConversion
import com.dynasty.ringsizer.core.common.sizing.SizeSystem
import com.dynasty.ringsizer.core.designsystem.components.AppTopBar
import com.dynasty.ringsizer.core.designsystem.components.GhostButton
import com.dynasty.ringsizer.core.designsystem.components.PrimaryButton
import com.dynasty.ringsizer.core.designsystem.components.SegmentedControl
import com.dynasty.ringsizer.core.designsystem.components.StepperCircleButton
import com.dynasty.ringsizer.core.designsystem.theme.ringSizerColors

@Composable
fun ConverterScreenContent(
    selectedSystem: SizeSystem,
    conversion: RingSizeConversion,
    onBackClick: () -> Unit,
    onSystemSelected: (SizeSystem) -> Unit,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit,
    onCopyClick: () -> Unit,
    onFullChartClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val extended = MaterialTheme.ringSizerColors
    val primaryLabel = when (selectedSystem) {
        SizeSystem.US -> conversion.usLabel
        SizeSystem.UK -> conversion.ukLabel
        SizeSystem.EU -> conversion.euLabel
        SizeSystem.JP -> conversion.jpLabel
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
                title = stringResource(R.string.converter_title),
                onBackClick = onBackClick
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(top = 10.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                SegmentedControl(
                    options = SizeSystem.entries.toList(),
                    selected = selectedSystem,
                    onSelect = onSystemSelected,
                    label = { stringResource(it.labelRes) }
                )

                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = extended.card,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 22.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        StepperCircleButton(
                            symbol = "−",
                            contentDescription = "Decrease size",
                            onClick = onDecrement
                        )
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = primaryLabel,
                                fontSize = 52.sp,
                                fontWeight = FontWeight.Light,
                                letterSpacing = (-2).sp,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = stringResource(selectedSystem.fullNameRes),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = extended.goldDeep
                            )
                        }
                        StepperCircleButton(
                            symbol = "+",
                            contentDescription = "Increase size",
                            onClick = onIncrement
                        )
                    }
                }

                // Conversion grid
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ConversionChip("US", conversion.usLabel, Modifier.weight(1f))
                    ConversionChip("UK", conversion.ukLabel, Modifier.weight(1f))
                    ConversionChip("EU", conversion.euLabel, Modifier.weight(1f))
                    ConversionChip("JP", conversion.jpLabel, Modifier.weight(1f))
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                GhostButton(
                    text = stringResource(R.string.converter_full_chart),
                    onClick = onFullChartClick,
                    modifier = Modifier.weight(1f)
                )
                PrimaryButton(
                    text = stringResource(R.string.converter_copy),
                    onClick = onCopyClick,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun ConversionChip(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.ringSizerColors.card,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = label,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onBackground
            )
        }
    }
}