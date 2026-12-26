package com.dynasty.ringsizer.features.result.presentation.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp
import com.dynasty.ringsizer.R
import com.dynasty.ringsizer.core.common.sizing.RingSizeConversion
import com.dynasty.ringsizer.core.common.sizing.SizeSystem

@Composable
fun ResultAlsoInLine(
    conversion: RingSizeConversion,
    selectedSystem: SizeSystem,
    modifier: Modifier = Modifier
) {
    Text(
        text = alsoInLine(conversion, selectedSystem),
        fontSize = 13.sp,
        lineHeight = 18.sp,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
        modifier = modifier.fillMaxWidth()
    )
}

@Composable
private fun alsoInLine(conversion: RingSizeConversion, selected: SizeSystem): String =
    when (selected) {
        SizeSystem.US -> stringResource(
            R.string.result_also_us_selected,
            conversion.ukLabel, conversion.euLabel, conversion.jpLabel
        )
        SizeSystem.UK -> stringResource(
            R.string.result_also_uk_selected,
            conversion.usLabel, conversion.euLabel, conversion.jpLabel
        )
        SizeSystem.EU -> stringResource(
            R.string.result_also_eu_selected,
            conversion.usLabel, conversion.ukLabel, conversion.jpLabel
        )
        SizeSystem.JP -> stringResource(
            R.string.result_also_jp_selected,
            conversion.usLabel, conversion.ukLabel, conversion.euLabel
        )
    }