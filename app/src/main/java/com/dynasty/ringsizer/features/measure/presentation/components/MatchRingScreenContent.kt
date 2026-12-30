package com.dynasty.ringsizer.features.measure.presentation.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dynasty.ringsizer.R
import com.dynasty.ringsizer.core.designsystem.components.DialogAction
import com.dynasty.ringsizer.core.designsystem.components.DialogActionStyle
import com.dynasty.ringsizer.core.designsystem.components.RingSizerDialog
import com.dynasty.ringsizer.core.designsystem.components.StepperCircleButton
import com.dynasty.ringsizer.features.measure.presentation.state.MatchRingState

@Composable
fun MatchRingScreenContent(
    state: MatchRingState,
    onBackClick: () -> Unit,
    onDiameterChanged: (Double) -> Unit,
    onStep: (Double) -> Unit,
    onPinch: (Float) -> Unit,
    onSeeResultClick: () -> Unit,
    onShowAnywayClick: () -> Unit,
    onDismissUnlikelyDialog: () -> Unit,
    onCalibrateClick: () -> Unit,
    onKeypadOpen: () -> Unit,
    onKeypadDismiss: () -> Unit,
    onKeypadConfirm: (String) -> Unit,
    onScreenChangedDismiss: () -> Unit,
    onScreenChangedCalibrate: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (state.showUnlikelyDialog) {
        UnlikelyReadingDialog(
            displayDiameterMm = state.diameterMm,
            isAbove = state.diameterMm > state.sizingConfig.usualMaxDiameterMm,
            onMeasureAgain = onDismissUnlikelyDialog,
            onShowAnyway = onShowAnywayClick
        )
    }

    if (state.showScreenChangedDialog) {
        RingSizerDialog(
            title = stringResource(R.string.screen_changed_title),
            body = stringResource(R.string.screen_changed_body),
            actions = listOf(
                DialogAction(
                    label = stringResource(R.string.screen_changed_calibrate),
                    style = DialogActionStyle.Main,
                    onClick = onScreenChangedCalibrate
                ),
                DialogAction(
                    label = stringResource(R.string.screen_changed_not_now),
                    style = DialogActionStyle.Text,
                    onClick = onScreenChangedDismiss
                )
            ),
            onDismiss = onScreenChangedDismiss
        )
    }

    if (state.showKeypad) {
        KeypadDialog(
            initialValue = String.format(
                LocalLocale.current.platformLocale,
                "%.1f",
                state.diameterMm
            ),
            onDismiss = onKeypadDismiss,
            onConfirm = onKeypadConfirm
        )
    }

    val accent = MaterialTheme.colorScheme.primary
    val ink = MaterialTheme.colorScheme.onBackground
    val muted = MaterialTheme.colorScheme.onSurfaceVariant

    val formattedDiameter = String.format(
        LocalLocale.current.platformLocale,
        "%.1f",
        state.diameterMm
    )
    val formattedAccuracy = String.format(
        LocalLocale.current.platformLocale,
        "%.1f",
        state.accuracyMm
    )

    Surface(
        modifier = modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        if (!state.isInitialized) return@Surface

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(start = 24.dp, end = 24.dp, bottom = 32.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                IconButton(
                    onClick = onBackClick,
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_arrow_back),
                        contentDescription = stringResource(R.string.measure_back_cd),
                        tint = ink
                    )
                }
                Text(
                    text = stringResource(R.string.measure_match_title),
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Medium,
                    color = ink
                )
            }

            Text(
                text = stringResource(R.string.measure_match_instruction),
                fontSize = 15.sp,
                lineHeight = 22.sp,
                color = muted
            )

            val currentOnPinch by rememberUpdatedState(onPinch)

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .pointerInput(Unit) {
                        detectTransformGestures { _, _, zoom, _ ->
                            if (zoom != 1f) currentOnPinch(zoom)
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val radiusPx = (state.circleDiameterPx / 2f)
                        .coerceAtMost(size.minDimension * 0.48f)
                    drawCircle(
                        color = accent,
                        radius = radiusPx,
                        style = Stroke(width = 2.5.dp.toPx())
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onKeypadOpen)
                    .padding(bottom = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = buildAnnotatedString {
                        withStyle(
                            SpanStyle(
                                fontSize = 48.sp,
                                fontWeight = FontWeight.Light,
                                letterSpacing = (-1).sp,
                                color = ink
                            )
                        ) { append(formattedDiameter) }
                        withStyle(SpanStyle(fontSize = 20.sp, color = muted)) {
                            append(" mm")
                        }
                    }
                )
                Text(
                    text = stringResource(R.string.measure_match_diameter_label),
                    fontSize = 13.sp,
                    color = muted
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StepperCircleButton(
                    symbol = "−",
                    contentDescription = stringResource(R.string.measure_decrease_cd),
                    onClick = { onStep(-MatchRingState.STEP_MM) }
                )
                Slider(
                    value = state.diameterMm.toFloat(),
                    onValueChange = { onDiameterChanged(it.toDouble()) },
                    valueRange = state.sliderMin.toFloat()..state.sliderMax.toFloat(),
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
                    onClick = { onStep(MatchRingState.STEP_MM) }
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onCalibrateClick)
                    .padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(if (state.isCalibrated) accent else muted)
                )
                Spacer(modifier = Modifier.size(8.dp))
                Text(
                    text = stringResource(
                        if (state.isCalibrated) R.string.measure_status_calibrated_fmt
                        else R.string.measure_status_estimated_fmt,
                        formattedAccuracy
                    ),
                    fontSize = 13.sp,
                    color = muted
                )
            }

            Button(
                onClick = onSeeResultClick,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = ink,
                    contentColor = MaterialTheme.colorScheme.background
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
            ) {
                Text(
                    text = stringResource(R.string.measure_see_result),
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

@Composable
private fun KeypadDialog(
    initialValue: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var input by remember { mutableStateOf(initialValue) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = stringResource(R.string.measure_keypad_title)) },
        text = {
            OutlinedTextField(
                value = input,
                onValueChange = { newText ->
                    input = newText.filter { it.isDigit() || it == '.' }
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                suffix = { Text(stringResource(R.string.unit_mm)) },
                modifier = Modifier.fillMaxWidth()
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = stringResource(R.string.measure_keypad_cancel))
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(input) }) {
                Text(
                    text = stringResource(R.string.measure_keypad_confirm),
                    color = MaterialTheme.colorScheme.onBackground,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    )
}