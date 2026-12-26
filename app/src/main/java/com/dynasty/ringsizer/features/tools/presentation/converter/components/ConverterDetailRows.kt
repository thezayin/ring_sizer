package com.dynasty.ringsizer.features.tools.presentation.converter.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import com.dynasty.ringsizer.R
import com.dynasty.ringsizer.core.common.sizing.RingSizeConversion
import com.dynasty.ringsizer.core.common.sizing.SizeSystem
import com.dynasty.ringsizer.core.designsystem.components.HairlineDivider
import com.dynasty.ringsizer.core.designsystem.components.KeyValueRow

@Composable
fun ConverterDetailRows(
    selectedSystem: SizeSystem,
    conversion: RingSizeConversion,
    modifier: Modifier = Modifier
) {
    val locale = LocalConfiguration.current.locales[0]
    val diameterStr = remember(conversion.diameterMm, locale) {
        String.format(locale, "%.1f", conversion.diameterMm)
    }
    val circumferenceStr = remember(conversion.circumferenceMm, locale) {
        String.format(locale, "%.1f", conversion.circumferenceMm)
    }

    Column(modifier = modifier.fillMaxWidth()) {
        HairlineDivider()
        SizeSystem.entries.filter { it != selectedSystem }.forEach { system ->
            val value = when (system) {
                SizeSystem.US -> conversion.usLabel
                SizeSystem.UK -> conversion.ukLabel
                SizeSystem.EU -> conversion.euLabel
                SizeSystem.JP -> conversion.jpLabel
            }
            KeyValueRow(
                label = stringResource(system.labelRes),
                value = value,
                showBottomDivider = true
            )
        }
        KeyValueRow(
            label = stringResource(R.string.result_detail_diameter),
            value = stringResource(R.string.result_diameter_fmt, diameterStr),
            showBottomDivider = true
        )
        KeyValueRow(
            label = stringResource(R.string.result_detail_circumference),
            value = stringResource(R.string.result_circumference_fmt, circumferenceStr),
            showBottomDivider = true
        )
    }
}