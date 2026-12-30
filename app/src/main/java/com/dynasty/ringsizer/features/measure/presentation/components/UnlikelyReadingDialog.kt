package com.dynasty.ringsizer.features.measure.presentation.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.res.stringResource
import com.dynasty.ringsizer.R
import com.dynasty.ringsizer.core.designsystem.components.DialogAction
import com.dynasty.ringsizer.core.designsystem.components.DialogActionStyle
import com.dynasty.ringsizer.core.designsystem.components.RingSizerDialog

@Composable
fun UnlikelyReadingDialog(
    displayDiameterMm: Double,
    isAbove: Boolean,
    onMeasureAgain: () -> Unit,
    onShowAnyway: () -> Unit
) {
    val locale = LocalLocale.current.platformLocale
    val diameterStr = String.format(locale, "%.1f", displayDiameterMm)
    val bodyRes = if (isAbove) {
        R.string.measure_unlikely_body_above_fmt
    } else {
        R.string.measure_unlikely_body_below_fmt
    }
    RingSizerDialog(
        title = stringResource(R.string.measure_unlikely_title),
        body = stringResource(bodyRes, diameterStr),
        actions = listOf(
            DialogAction(
                label = stringResource(R.string.measure_unlikely_measure_again),
                style = DialogActionStyle.Main,
                onClick = onMeasureAgain
            ),
            DialogAction(
                label = stringResource(R.string.measure_unlikely_show_anyway),
                style = DialogActionStyle.Text,
                onClick = onShowAnyway
            )
        ),
        onDismiss = onMeasureAgain
    )
}