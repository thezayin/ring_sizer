package com.dynasty.ringsizer.features.measure.presentation.components

import android.graphics.Paint
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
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
import com.dynasty.ringsizer.features.measure.presentation.state.PaperStripState
import kotlin.math.roundToInt

@Composable
fun PaperStripMeasureScreenContent(
    state: PaperStripState,
    onBackClick: () -> Unit,
    onHowToClick: () -> Unit,
    onCircumferenceChanged: (Double) -> Unit,
    onStep: (Double) -> Unit,
    onSeeResultClick: () -> Unit,
    onShowAnywayClick: () -> Unit,
    onDismissUnlikelyDialog: () -> Unit,
    onCalibrateClick: () -> Unit,
    modifier: Modifier = Modifier,
    hapticsEnabled: Boolean = true
) {
    val extended = MaterialTheme.ringSizerColors
    val accent = extended.indigo
    val ink = MaterialTheme.colorScheme.onBackground
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    val density = LocalDensity.current
    val haptics = LocalHapticFeedback.current
    val currentHapticsEnabled by rememberUpdatedState(hapticsEnabled)
    val locale = LocalLocale.current.platformLocale

    val formattedCirc = String.format(locale, "%.1f", state.circumferenceMm)
    val formattedAcc = String.format(locale, "%.1f", state.accuracyMm)

    if (state.showUnlikelyDialog) {
        RingSizerDialog(
            title = stringResource(R.string.measure_unlikely_title),
            body = stringResource(R.string.measure_unlikely_body),
            tone = DialogTone.WARNING,
            highlightText = "$formattedCirc mm",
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

    val labelPaint = remember(muted, density) {
        Paint().apply {
            isAntiAlias = true
            color = muted.toArgb()
            textSize = with(density) { 11.sp.toPx() }
        }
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
                    text = stringResource(R.string.measure_strip_title),
                    fontSize = 17.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = (-0.2).sp,
                    color = ink,
                    modifier = Modifier.weight(1f)
                )
                TextButton(onClick = onHowToClick) {
                    Text(
                        text = stringResource(R.string.measure_strip_how_to),
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = accent
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = stringResource(R.string.measure_strip_ruler_instruction),
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                    color = muted,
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
                        text = "±$formattedAcc mm",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = pillContent,
                        maxLines = 1
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Elevated ruler card with scrollable physical ticks & fixed readout
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                shape = RoundedCornerShape(24.dp),
                color = extended.card,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                shadowElevation = 2.dp
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(start = 18.dp, end = 16.dp)
                        .clipToBounds()
                ) {
                    val currentCirc by rememberUpdatedState(state.circumferenceMm)
                    val currentPxPerMm by rememberUpdatedState(state.pxPerMm)
                    val currentOnChanged by rememberUpdatedState(onCircumferenceChanged)

                    var viewportHeightPx by remember { mutableFloatStateOf(0f) }
                    var lastHapticMm by remember { mutableStateOf<Int?>(null) }

                    val contentHeightPx = (PaperStripState.RULER_MAX_MM * state.pxPerMm).toFloat()
                    val maxScrollPx = (contentHeightPx - viewportHeightPx).coerceAtLeast(0f)

                    val markerY = (state.circumferenceMm * state.pxPerMm).toFloat()
                    val scrollOffsetPx = when {
                        viewportHeightPx <= 0f -> 0f
                        markerY > viewportHeightPx * 0.85f ->
                            (markerY - viewportHeightPx * 0.85f).coerceAtMost(maxScrollPx)
                        else -> 0f
                    }

                    // Ruler touch & drawing surface
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .onSizeChanged { viewportHeightPx = it.height.toFloat() }
                            .pointerInput(Unit) {
                                detectVerticalDragGestures { change, dragAmount ->
                                    change.consume()
                                    val pxPerMm = currentPxPerMm
                                    if (pxPerMm > 0.0) {
                                        val newCirc = currentCirc + (dragAmount / pxPerMm)
                                        val newMmInt = newCirc.roundToInt()
                                        val prev = lastHapticMm
                                        if (prev == null) {
                                            lastHapticMm = newMmInt
                                        } else if (newMmInt != prev) {
                                            if (currentHapticsEnabled) {
                                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            }
                                            lastHapticMm = newMmInt
                                        }
                                        currentOnChanged(newCirc)
                                    }
                                }
                            }
                    ) {
                        Canvas(
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer { translationY = -scrollOffsetPx }
                        ) {
                            val pxPerMm = state.pxPerMm.toFloat().coerceAtLeast(1f)
                            val rulerX = 0f
                            val majorTick = 26.dp.toPx()
                            val minorTick = 12.dp.toPx()
                            val labelX = 32.dp.toPx()
                            val labelBaselineOffset = with(density) { 4.dp.toPx() }
                            val maxMm = PaperStripState.RULER_MAX_MM

                            drawLine(
                                color = muted.copy(alpha = 0.55f),
                                start = Offset(rulerX, 0f),
                                end = Offset(rulerX, maxMm * pxPerMm),
                                strokeWidth = 1.2.dp.toPx()
                            )
                            for (mm in 0..maxMm) {
                                val y = mm * pxPerMm
                                val isMajor = mm % 10 == 0
                                val tickLen = if (isMajor) majorTick else minorTick
                                drawLine(
                                    color = if (isMajor) ink.copy(alpha = 0.7f) else muted.copy(alpha = 0.5f),
                                    start = Offset(rulerX, y),
                                    end = Offset(rulerX + tickLen, y),
                                    strokeWidth = if (isMajor) 1.4.dp.toPx() else 1.dp.toPx()
                                )
                                if (isMajor) {
                                    drawContext.canvas.nativeCanvas.drawText(
                                        mm.toString(),
                                        labelX,
                                        y + labelBaselineOffset,
                                        labelPaint
                                    )
                                }
                            }

                            // Soft indigo marker line & handle dot
                            val markerYContent = (state.circumferenceMm * state.pxPerMm).toFloat()
                            drawLine(
                                color = accent.copy(alpha = 0.22f),
                                start = Offset(rulerX, markerYContent),
                                end = Offset(size.width, markerYContent),
                                strokeWidth = 8.dp.toPx()
                            )
                            drawLine(
                                color = accent,
                                start = Offset(rulerX, markerYContent),
                                end = Offset(size.width, markerYContent),
                                strokeWidth = 2.2.dp.toPx()
                            )
                            drawCircle(
                                color = accent,
                                radius = 7.dp.toPx(),
                                center = Offset(rulerX + 4.dp.toPx(), markerYContent)
                            )
                        }
                    }

                    // Fixed right-side readout + steppers
                    Column(
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .padding(start = 88.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = buildAnnotatedString {
                                withStyle(
                                    SpanStyle(
                                        fontSize = 44.sp,
                                        fontWeight = FontWeight.Light,
                                        letterSpacing = (-1.5).sp,
                                        color = ink
                                    )
                                ) {
                                    append(formattedCirc)
                                }
                                withStyle(
                                    SpanStyle(
                                        fontSize = 17.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = muted
                                    )
                                ) {
                                    append(" mm")
                                }
                            }
                        )
                        Text(
                            text = stringResource(R.string.measure_strip_circumference_label),
                            fontSize = 13.sp,
                            color = muted
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                            StepperCircleButton(
                                symbol = "−",
                                contentDescription = stringResource(R.string.measure_decrease_cd),
                                onClick = { onStep(-PaperStripState.STEP_MM) }
                            )
                            StepperCircleButton(
                                symbol = "+",
                                contentDescription = stringResource(R.string.measure_increase_cd),
                                onClick = { onStep(PaperStripState.STEP_MM) }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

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