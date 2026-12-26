package com.dynasty.ringsizer.features.measure.presentation.components

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.SliderState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dynasty.ringsizer.R
import com.dynasty.ringsizer.core.designsystem.components.DialogAction
import com.dynasty.ringsizer.core.designsystem.components.DialogActionStyle
import com.dynasty.ringsizer.core.designsystem.components.DialogTone
import com.dynasty.ringsizer.core.designsystem.components.RingSizerDialog
import com.dynasty.ringsizer.core.designsystem.components.StepperCircleButton
import com.dynasty.ringsizer.core.designsystem.theme.ringSizerColors
import com.dynasty.ringsizer.features.measure.presentation.state.MatchRingState
import kotlin.math.abs
import kotlin.math.roundToInt

private const val MIN_DIAMETER_MM = 11.5
private const val MAX_DIAMETER_MM = 24.5
private const val STEP_MM = 0.1

private fun diameterToFraction(diameterMm: Double): Float {
    val minD = MIN_DIAMETER_MM.toFloat()
    val maxD = MAX_DIAMETER_MM.toFloat()
    return ((diameterMm.toFloat() - minD) / (maxD - minD)).coerceIn(0f, 1f)
}

private fun fractionToDiameter(fraction: Float): Double {
    val minD = MIN_DIAMETER_MM.toFloat()
    val maxD = MAX_DIAMETER_MM.toFloat()
    return (minD + fraction.coerceIn(0f, 1f) * (maxD - minD)).toDouble()
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MatchRingScreenContent(
    state: MatchRingState,
    onBackClick: () -> Unit,
    onDiameterChanged: (Double) -> Unit,
    onStep: (Double) -> Unit,
    onReadoutClick: () -> Unit,
    onKeypadDismiss: () -> Unit,
    onKeypadConfirm: (String) -> Unit,
    onSeeResultClick: () -> Unit,
    onShowAnywayClick: () -> Unit,
    onDismissUnlikelyDialog: () -> Unit,
    onCalibrateClick: () -> Unit,
    modifier: Modifier = Modifier,
    hapticsEnabled: Boolean = true
) {
    val extended = MaterialTheme.ringSizerColors
    val ink = MaterialTheme.colorScheme.onBackground
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    val haptics = LocalHapticFeedback.current
    val currentHapticsEnabled by rememberUpdatedState(hapticsEnabled)
    val currentDiameter by rememberUpdatedState(state.diameterMm)
    val currentOnDiameterChanged by rememberUpdatedState(onDiameterChanged)
    val locale = LocalLocale.current.platformLocale

    val formattedDiameter = String.format(locale, "%.1f", state.diameterMm)
    val formattedAcc = String.format(locale, "%.1f", state.accuracyMm)

    // Track last 0.5 mm detent so slider/pinch haptics feel crisp instead of buzzing constantly
    var lastHapticHalfMm by remember { mutableStateOf<Int?>(null) }
    val triggerDetentHaptic: (Double) -> Unit = { diameterMm ->
        val halfMmBucket = (diameterMm * 2.0).roundToInt()
        val prev = lastHapticHalfMm
        if (prev == null) {
            lastHapticHalfMm = halfMmBucket
        } else if (halfMmBucket != prev) {
            if (currentHapticsEnabled) {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            }
            lastHapticHalfMm = halfMmBucket
        }
    }

    val sliderState = remember {
        SliderState(value = diameterToFraction(state.diameterMm))
    }

    LaunchedEffect(state.diameterMm) {
        val target = diameterToFraction(state.diameterMm)
        if (abs(sliderState.value - target) > 0.001f) {
            sliderState.value = target
        }
    }

    if (state.showUnlikelyDialog) {
        RingSizerDialog(
            title = stringResource(R.string.measure_unlikely_title),
            body = stringResource(R.string.measure_unlikely_body),
            tone = DialogTone.WARNING,
            highlightText = "$formattedDiameter mm",
            actions = listOf(
                DialogAction(
                    label = stringResource(R.string.measure_unlikely_measure_again),
                    style = DialogActionStyle.Main,
                    onClick = onDismissUnlikelyDialog
                ),
                DialogAction(
                    label = stringResource(R.string.measure_unlikely_show_anyway),
                    style = DialogActionStyle.Text,
                    onClick = onShowAnywayClick
                )
            ),
            onDismiss = onDismissUnlikelyDialog
        )
    }

    if (state.showKeypad) {
        var inputText by remember(state.diameterMm) {
            mutableStateOf(String.format(locale, "%.1f", state.diameterMm))
        }
        AlertDialog(
            onDismissRequest = onKeypadDismiss,
            containerColor = extended.card,
            title = {
                Text(
                    text = stringResource(R.string.measure_keypad_title),
                    fontWeight = FontWeight.SemiBold,
                    color = ink
                )
            },
            text = {
                OutlinedTextField(
                    value = inputText,
                    onValueChange = { inputText = it },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    suffix = { Text(stringResource(R.string.unit_mm), color = muted) },
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = extended.gold,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                        cursorColor = extended.gold
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            },
            dismissButton = {
                TextButton(onClick = onKeypadDismiss) {
                    Text(
                        text = stringResource(R.string.measure_keypad_cancel),
                        color = muted
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { onKeypadConfirm(inputText) }) {
                    Text(
                        text = stringResource(R.string.measure_keypad_confirm),
                        color = extended.goldDeep,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        )
    }

    Surface(
        modifier = modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        if (!state.isInitialized) {
            return@Surface
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(start = 22.dp, end = 22.dp, bottom = 24.dp)
        ) {
            // Top bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                IconButton(
                    onClick = onBackClick,
                    modifier = Modifier.size(44.dp)
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_arrow_back),
                        contentDescription = stringResource(R.string.measure_back_cd),
                        tint = ink
                    )
                }
                Text(
                    text = stringResource(R.string.measure_match_title),
                    fontSize = 17.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = (-0.2).sp,
                    color = ink,
                    modifier = Modifier.weight(1f)
                )

                val pillBg = if (state.isCalibrated) {
                    extended.emeraldSoft
                } else {
                    MaterialTheme.colorScheme.surface
                }
                val pillContent = if (state.isCalibrated) {
                    extended.emerald
                } else {
                    muted
                }
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(100.dp))
                        .background(pillBg)
                        .clickable(onClick = onCalibrateClick)
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(pillContent)
                    )
                    Text(
                        text = stringResource(
                            if (state.isCalibrated) R.string.measure_status_calibrated_fmt
                            else R.string.measure_status_estimated_fmt,
                            formattedAcc
                        ),
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = pillContent,
                        maxLines = 1
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = stringResource(R.string.measure_match_instruction),
                fontSize = 14.sp,
                lineHeight = 20.sp,
                color = muted
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Elevated ring-matching stage card
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                shape = RoundedCornerShape(26.dp),
                color = extended.card,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                shadowElevation = 2.dp
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(Unit) {
                            detectTransformGestures { _, _, zoom, _ ->
                                if (zoom != 1f) {
                                    val next = (currentDiameter * zoom)
                                        .coerceIn(MIN_DIAMETER_MM, MAX_DIAMETER_MM)
                                    triggerDetentHaptic(next)
                                    currentOnDiameterChanged(next)
                                }
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val cx = size.width / 2f
                        val cy = size.height / 2f
                        val radiusPx = ((state.diameterMm * state.pxPerMm) / 2.0)
                            .toFloat()
                            .coerceIn(20f, size.minDimension * 0.45f)

                        // Soft gold radial glow
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(extended.goldGlow, Color.Transparent),
                                center = Offset(cx, cy),
                                radius = radiusPx * 1.45f
                            ),
                            radius = radiusPx * 1.45f,
                            center = Offset(cx, cy)
                        )

                        // Crosshair guides
                        val dash = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)
                        drawLine(
                            color = muted.copy(alpha = 0.25f),
                            start = Offset(cx - radiusPx - 20.dp.toPx(), cy),
                            end = Offset(cx + radiusPx + 20.dp.toPx(), cy),
                            strokeWidth = 1.dp.toPx(),
                            pathEffect = dash
                        )
                        drawLine(
                            color = muted.copy(alpha = 0.25f),
                            start = Offset(cx, cy - radiusPx - 20.dp.toPx()),
                            end = Offset(cx, cy + radiusPx + 20.dp.toPx()),
                            strokeWidth = 1.dp.toPx(),
                            pathEffect = dash
                        )

                        // Tinted ring interior
                        drawCircle(
                            color = extended.goldSoft.copy(alpha = 0.55f),
                            radius = radiusPx,
                            center = Offset(cx, cy)
                        )

                        // Outer ring edge
                        drawCircle(
                            color = extended.gold,
                            radius = radiusPx,
                            center = Offset(cx, cy),
                            style = Stroke(width = 2.8.dp.toPx())
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Tappable diameter readout
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .clickable(onClick = onReadoutClick)
                    .padding(vertical = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = buildAnnotatedString {
                        withStyle(
                            SpanStyle(
                                fontSize = 36.sp,
                                fontWeight = FontWeight.Light,
                                letterSpacing = (-1.2).sp,
                                color = ink
                            )
                        ) {
                            append(formattedDiameter)
                        }
                        withStyle(
                            SpanStyle(
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Medium,
                                color = muted
                            )
                        ) {
                            append(" mm")
                        }
                    },
                    textAlign = TextAlign.Center
                )
                Text(
                    text = stringResource(R.string.measure_match_diameter_label),
                    fontSize = 12.5.sp,
                    color = muted
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Fine-adjust slider + steppers
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StepperCircleButton(
                    symbol = "−",
                    contentDescription = stringResource(R.string.measure_decrease_cd),
                    onClick = {
                        if (hapticsEnabled) {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        }
                        onStep(-STEP_MM)
                    }
                )
                Slider(
                    state = sliderState,
                    onValueChange = { fraction ->
                        sliderState.value = fraction
                        val next = fractionToDiameter(fraction)
                        triggerDetentHaptic(next)
                        onDiameterChanged(next)
                    },
                    colors = SliderDefaults.colors(
                        thumbColor = extended.gold,
                        activeTrackColor = extended.gold,
                        inactiveTrackColor = MaterialTheme.colorScheme.outline
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .widthIn(min = 120.dp)
                )
                StepperCircleButton(
                    symbol = "+",
                    contentDescription = stringResource(R.string.measure_increase_cd),
                    onClick = {
                        if (hapticsEnabled) {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        }
                        onStep(STEP_MM)
                    }
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Button(
                onClick = onSeeResultClick,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = ink,
                    contentColor = MaterialTheme.colorScheme.background
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
            ) {
                Text(
                    text = stringResource(R.string.measure_see_result),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}