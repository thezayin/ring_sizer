package com.dynasty.ringsizer.features.measure.presentation.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import com.dynasty.ringsizer.core.designsystem.components.RingSizerDialog
import com.dynasty.ringsizer.core.designsystem.components.StepperCircleButton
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
    onScreenChangedDismiss: () -> Unit,
    onScreenChangedCalibrate: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (state.showUnlikelyDialog) {
        UnlikelyReadingDialog(
            displayDiameterMm = state.diameterMm,
            isAbove = state.circumferenceMm > state.sizingConfig.usualMaxCircumferenceMm,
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

    val accent = MaterialTheme.colorScheme.primary
    val ink = MaterialTheme.colorScheme.onBackground
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    val density = LocalDensity.current
    val haptics = LocalHapticFeedback.current

    val formattedCirc = String.format(LocalLocale.current.platformLocale, "%.1f", state.circumferenceMm)
    val formattedAcc = String.format(LocalLocale.current.platformLocale, "%.1f", state.accuracyMm)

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
                    text = stringResource(R.string.measure_strip_title),
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Medium,
                    color = ink,
                    modifier = Modifier.weight(1f)
                )
                TextButton(onClick = onHowToClick) {
                    Text(
                        text = stringResource(R.string.measure_strip_how_to),
                        fontSize = 15.sp,
                        color = muted
                    )
                }
            }

            Text(
                text = stringResource(R.string.measure_strip_ruler_instruction),
                fontSize = 15.sp,
                lineHeight = 22.sp,
                color = muted,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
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
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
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
                        val maxMm = PaperStripState.RULER_MAX_MM

                        drawLine(
                            color = muted,
                            start = Offset(rulerX, 0f),
                            end = Offset(rulerX, maxMm * pxPerMm),
                            strokeWidth = 1.dp.toPx()
                        )
                        for (mm in 0..maxMm) {
                            val y = mm * pxPerMm
                            val tickLen = if (mm % 10 == 0) majorTick else minorTick
                            drawLine(
                                color = muted,
                                start = Offset(rulerX, y),
                                end = Offset(rulerX + tickLen, y),
                                strokeWidth = 1.dp.toPx()
                            )
                        }
                        val markerYContent = state.circumferenceMm * state.pxPerMm
                        drawLine(
                            color = accent,
                            start = Offset(rulerX, markerYContent.toFloat()),
                            end = Offset(size.width, markerYContent.toFloat()),
                            strokeWidth = 2.dp.toPx()
                        )
                        drawCircle(
                            color = accent,
                            radius = 6.dp.toPx(),
                            center = Offset(rulerX, markerYContent.toFloat())
                        )
                    }

                    Column(
                        modifier = Modifier
                            .padding(start = 32.dp)
                            .graphicsLayer { translationY = -scrollOffsetPx }
                    ) {
                        val stepDp = with(density) { (10.0 * state.pxPerMm).toFloat().toDp() }
                        for (mm in 0..PaperStripState.RULER_MAX_MM step 10) {
                            Box(
                                modifier = Modifier
                                    .height(stepDp)
                                    .fillMaxWidth(),
                                contentAlignment = Alignment.TopStart
                            ) {
                                Text(
                                    text = mm.toString(),
                                    fontSize = 11.sp,
                                    color = muted
                                )
                            }
                        }
                    }
                }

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
                                    letterSpacing = (-1).sp,
                                    color = ink
                                )
                            ) { append(formattedCirc) }
                            withStyle(SpanStyle(fontSize = 18.sp, color = muted)) {
                                append(" mm")
                            }
                        }
                    )
                    Text(
                        text = stringResource(R.string.measure_strip_circumference_label),
                        fontSize = 13.sp,
                        color = muted
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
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

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onCalibrateClick)
                    .padding(top = 12.dp, bottom = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(if (state.isCalibrated) accent else muted)
                )
                Text(
                    text = stringResource(
                        if (state.isCalibrated) R.string.measure_strip_status_calibrated_fmt
                        else R.string.measure_strip_status_estimated_fmt,
                        formattedAcc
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