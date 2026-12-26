package com.dynasty.ringsizer.features.calibration.presentation.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import com.dynasty.ringsizer.core.common.sizing.CalibrationReference
import com.dynasty.ringsizer.core.designsystem.theme.ringSizerColors
import kotlin.math.abs

private const val CARD_ASPECT_RATIO = 53.98f / 85.6f
private const val MIN_OBJECT_PX = 80f
private const val HAPTIC_STEP_PX = 16f

@Composable
fun CalibrationObjectCanvas(
    reference: CalibrationReference,
    referenceMm: Double,
    objectWidthPx: Float,
    pxPerMm: Double,
    onObjectWidthPxChanged: (Float) -> Unit,
    modifier: Modifier = Modifier,
    hapticsEnabled: Boolean = true
) {
    val extended = MaterialTheme.ringSizerColors
    val outlineColor = extended.gold
    val fillColor = extended.goldSoft
    val guideColor = extended.goldDeep.copy(alpha = 0.45f)

    val haptics = LocalHapticFeedback.current
    val currentHapticsEnabled by rememberUpdatedState(hapticsEnabled)
    val currentObjectWidthPx by rememberUpdatedState(objectWidthPx)
    val currentOnChanged by rememberUpdatedState(onObjectWidthPxChanged)

    var maxWidthPx by remember { mutableFloatStateOf(0f) }
    var lastHapticBucket by remember { mutableStateOf<Int?>(null) }

    val triggerHapticIfNeeded: (Float) -> Unit = { widthPx ->
        val bucket = (widthPx / HAPTIC_STEP_PX).toInt()
        val prev = lastHapticBucket
        if (prev == null) {
            lastHapticBucket = bucket
        } else if (bucket != prev) {
            if (currentHapticsEnabled) {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            }
            lastHapticBucket = bucket
        }
    }

    val isCard = reference == CalibrationReference.PAYMENT_CARD
    val isCustomObject = reference == CalibrationReference.KNOWN_OBJECT

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(230.dp)
            .clipToBounds()
            .onSizeChanged { size ->
                val usableWidth = size.width.toFloat().coerceAtLeast(MIN_OBJECT_PX)
                maxWidthPx = usableWidth
                // Keep stored objectWidthPx synced to the drawable canvas so px/mm stays accurate
                if (currentObjectWidthPx > usableWidth) {
                    currentOnChanged(usableWidth)
                }
            }
            .pointerInput(Unit) {
                detectHorizontalDragGestures(
                    onDragStart = {
                        lastHapticBucket = (currentObjectWidthPx / HAPTIC_STEP_PX).toInt()
                    },
                    onHorizontalDrag = { change, dragAmount ->
                        change.consume()
                        val upper = if (maxWidthPx > 0f) maxWidthPx else 1200f
                        val nextWidth = (currentObjectWidthPx + dragAmount * 2f)
                            .coerceIn(MIN_OBJECT_PX, upper)
                        if (abs(nextWidth - currentObjectWidthPx) > 0.25f) {
                            triggerHapticIfNeeded(nextWidth)
                            currentOnChanged(nextWidth)
                        }
                    }
                )
            }
            .pointerInput(Unit) {
                detectTransformGestures { _, _, zoom, _ ->
                    if (zoom != 1f) {
                        val upper = if (maxWidthPx > 0f) maxWidthPx else 1200f
                        val nextWidth = (currentObjectWidthPx * zoom)
                            .coerceIn(MIN_OBJECT_PX, upper)
                        if (abs(nextWidth - currentObjectWidthPx) > 0.25f) {
                            triggerHapticIfNeeded(nextWidth)
                            currentOnChanged(nextWidth)
                        }
                    }
                }
            }
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(230.dp)
        ) {
            val cx = size.width / 2f
            val cy = size.height / 2f
            val strokePx = 2.6.dp.toPx()
            val maxDrawable = (size.width - strokePx * 2f).coerceAtLeast(MIN_OBJECT_PX)
            val drawnWidth = objectWidthPx.coerceIn(MIN_OBJECT_PX, maxDrawable)

            when {
                isCard -> {
                    val maxHeight = size.height * 0.84f
                    val drawnHeight = (drawnWidth * CARD_ASPECT_RATIO).coerceAtMost(maxHeight)
                    val topLeft = Offset(cx - drawnWidth / 2f, cy - drawnHeight / 2f)
                    val corner = CornerRadius(12.dp.toPx(), 12.dp.toPx())

                    drawRoundRect(
                        color = fillColor,
                        topLeft = topLeft,
                        size = Size(drawnWidth, drawnHeight),
                        cornerRadius = corner
                    )
                    drawRoundRect(
                        color = outlineColor,
                        topLeft = topLeft,
                        size = Size(drawnWidth, drawnHeight),
                        cornerRadius = corner,
                        style = Stroke(width = strokePx)
                    )

                    val handleHalf = 14.dp.toPx()
                    drawLine(
                        color = outlineColor,
                        start = Offset(topLeft.x, cy - handleHalf),
                        end = Offset(topLeft.x, cy + handleHalf),
                        strokeWidth = 4.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        color = outlineColor,
                        start = Offset(topLeft.x + drawnWidth, cy - handleHalf),
                        end = Offset(topLeft.x + drawnWidth, cy + handleHalf),
                        strokeWidth = 4.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }

                isCustomObject -> {
                    val halfW = drawnWidth / 2f
                    val tickHalf = 26.dp.toPx()

                    drawLine(
                        color = guideColor,
                        start = Offset(cx - halfW, cy),
                        end = Offset(cx + halfW, cy),
                        strokeWidth = 1.6.dp.toPx()
                    )
                    drawLine(
                        color = outlineColor,
                        start = Offset(cx - halfW, cy - tickHalf),
                        end = Offset(cx - halfW, cy + tickHalf),
                        strokeWidth = strokePx,
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        color = outlineColor,
                        start = Offset(cx + halfW, cy - tickHalf),
                        end = Offset(cx + halfW, cy + tickHalf),
                        strokeWidth = strokePx,
                        cap = StrokeCap.Round
                    )
                    drawCircle(
                        color = outlineColor,
                        radius = 4.dp.toPx(),
                        center = Offset(cx - halfW, cy)
                    )
                    drawCircle(
                        color = outlineColor,
                        radius = 4.dp.toPx(),
                        center = Offset(cx + halfW, cy)
                    )
                }

                else -> {
                    val radius = (drawnWidth / 2f).coerceAtMost(size.minDimension * 0.44f)
                    drawCircle(
                        color = fillColor,
                        radius = radius,
                        center = Offset(cx, cy)
                    )
                    drawCircle(
                        color = outlineColor,
                        radius = radius,
                        center = Offset(cx, cy),
                        style = Stroke(width = strokePx)
                    )
                    drawLine(
                        color = guideColor,
                        start = Offset(cx - radius, cy),
                        end = Offset(cx + radius, cy),
                        strokeWidth = 1.4.dp.toPx()
                    )
                    drawCircle(
                        color = outlineColor,
                        radius = 3.5.dp.toPx(),
                        center = Offset(cx - radius, cy)
                    )
                    drawCircle(
                        color = outlineColor,
                        radius = 3.5.dp.toPx(),
                        center = Offset(cx + radius, cy)
                    )
                }
            }
        }
    }
}