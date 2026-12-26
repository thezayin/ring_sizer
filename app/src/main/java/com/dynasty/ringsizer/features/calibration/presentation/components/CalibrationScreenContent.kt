package com.dynasty.ringsizer.features.calibration.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dynasty.ringsizer.R
import com.dynasty.ringsizer.core.common.sizing.CalibrationReference
import com.dynasty.ringsizer.core.designsystem.components.DialogAction
import com.dynasty.ringsizer.core.designsystem.components.DialogActionStyle
import com.dynasty.ringsizer.core.designsystem.components.DialogTone
import com.dynasty.ringsizer.core.designsystem.components.RingSizerDialog
import com.dynasty.ringsizer.core.designsystem.components.SegmentedControl
import com.dynasty.ringsizer.core.designsystem.components.StepperCircleButton
import com.dynasty.ringsizer.core.designsystem.theme.ringSizerColors
import com.dynasty.ringsizer.features.calibration.presentation.state.CalibrationState
import java.util.Locale

private enum class CalibrationMode { CARD, COIN, OBJECT }

@Composable
fun CalibrationScreenContent(
    state: CalibrationState,
    showIntro: Boolean,
    onBackClick: () -> Unit,
    onReferenceSelected: (CalibrationReference) -> Unit,
    onCustomWidthChanged: (String) -> Unit,
    onObjectWidthUnitToggled: () -> Unit,
    onObjectWidthPxChanged: (Float) -> Unit,
    onNudgePx: (Float) -> Unit,
    onResetAdjustment: () -> Unit,
    onSaveClick: () -> Unit,
    onSaveAnywayClick: () -> Unit,
    onDismissScaleWarning: () -> Unit,
    onResetClick: () -> Unit,
    onDismissError: () -> Unit,
    modifier: Modifier = Modifier,
    hapticsEnabled: Boolean = true
) {
    val extended = MaterialTheme.ringSizerColors
    val ink = MaterialTheme.colorScheme.onBackground
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    val haptics = LocalHapticFeedback.current

    if (state.isError) {
        AlertDialog(
            onDismissRequest = onDismissError,
            containerColor = extended.card,
            title = { Text(text = stringResource(R.string.calibration_error_title)) },
            text = { Text(text = stringResource(R.string.calibration_error_fallback)) },
            confirmButton = {
                TextButton(onClick = onDismissError) {
                    Text(
                        text = stringResource(R.string.calibration_error_dismiss),
                        color = ink,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        )
    }

    if (state.showScaleWarningDialog) {
        val pxPerMmStr = String.format(Locale.getDefault(), "%.2f px/mm", state.pxPerMm)
        RingSizerDialog(
            title = stringResource(R.string.calibration_scale_warning_title),
            body = stringResource(R.string.calibration_warning_range),
            tone = DialogTone.WARNING,
            highlightText = if (state.pxPerMm > 0.0) pxPerMmStr else null,
            actions = listOf(
                DialogAction(
                    label = stringResource(R.string.calibration_scale_warning_go_back),
                    style = DialogActionStyle.Main,
                    onClick = onDismissScaleWarning
                ),
                DialogAction(
                    label = stringResource(R.string.calibration_scale_warning_save_anyway),
                    style = DialogActionStyle.Text,
                    onClick = onSaveAnywayClick
                )
            ),
            onDismiss = onDismissScaleWarning
        )
    }

    val activeMode = when (state.selectedReference) {
        CalibrationReference.PAYMENT_CARD -> CalibrationMode.CARD
        CalibrationReference.KNOWN_OBJECT -> CalibrationMode.OBJECT
        else -> CalibrationMode.COIN
    }

    Surface(
        modifier = modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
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
                        contentDescription = stringResource(R.string.calibration_back_cd),
                        tint = ink
                    )
                }
                Text(
                    text = stringResource(R.string.calibration_title),
                    fontSize = 17.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = (-0.2).sp,
                    color = ink,
                    modifier = Modifier.weight(1f)
                )

                val (pillBg, pillContent, pillText) = when {
                    state.isScaleUnusual -> Triple(
                        extended.amberSoft,
                        extended.amber,
                        "Check scale"
                    )
                    state.isCalibrated -> Triple(
                        extended.emeraldSoft,
                        extended.emerald,
                        stringResource(R.string.calibration_status_done)
                    )
                    state.hasAdjusted -> Triple(
                        extended.goldSoft,
                        extended.goldDeep,
                        stringResource(R.string.calibration_status_adjusted)
                    )
                    else -> Triple(
                        MaterialTheme.colorScheme.surface,
                        muted,
                        stringResource(R.string.calibration_status_not_yet)
                    )
                }

                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(100.dp))
                        .background(pillBg)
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
                        text = pillText,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = pillContent,
                        maxLines = 1
                    )
                }
            }

            // Middle scrollable content
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                if (showIntro) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(top = 4.dp)
                    ) {
                        Text(
                            text = stringResource(
                                when (activeMode) {
                                    CalibrationMode.CARD -> R.string.calibration_heading_card
                                    CalibrationMode.COIN -> R.string.calibration_heading_coin
                                    CalibrationMode.OBJECT -> R.string.calibration_heading_object
                                }
                            ),
                            fontSize = 26.sp,
                            lineHeight = 30.sp,
                            fontWeight = FontWeight.Light,
                            letterSpacing = (-0.5).sp,
                            color = ink
                        )
                        Text(
                            text = stringResource(
                                when (activeMode) {
                                    CalibrationMode.CARD -> R.string.calibration_body_card
                                    CalibrationMode.COIN -> R.string.calibration_body_coin
                                    CalibrationMode.OBJECT -> R.string.calibration_body_object
                                }
                            ),
                            fontSize = 14.sp,
                            lineHeight = 20.5.sp,
                            color = muted
                        )
                    }
                }

                // Animated segmented control
                SegmentedControl(
                    options = CalibrationMode.entries.toList(),
                    selected = activeMode,
                    onSelect = { mode ->
                        val nextRef = when (mode) {
                            CalibrationMode.CARD -> CalibrationReference.PAYMENT_CARD
                            CalibrationMode.COIN -> CalibrationReference.US_QUARTER
                            CalibrationMode.OBJECT -> CalibrationReference.KNOWN_OBJECT
                        }
                        onReferenceSelected(nextRef)
                    },
                    label = { mode ->
                        stringResource(
                            when (mode) {
                                CalibrationMode.CARD -> R.string.calibration_seg_card
                                CalibrationMode.COIN -> R.string.calibration_seg_coin
                                CalibrationMode.OBJECT -> R.string.calibration_seg_object
                            }
                        )
                    }
                )

                // Coin chips + UK £1 hint
                if (activeMode == CalibrationMode.COIN) {
                    CalibrationReferenceChipRow(
                        selected = state.selectedReference,
                        onSelect = onReferenceSelected
                    )
                    if (state.selectedReference == CalibrationReference.UK_1_POUND) {
                        Text(
                            text = stringResource(R.string.calibration_uk_pound_hint),
                            fontSize = 12.5.sp,
                            color = extended.goldDeep,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                // Custom width input with unit toggle
                if (activeMode == CalibrationMode.OBJECT) {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = extended.card,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        OutlinedTextField(
                            value = state.customWidthInput,
                            onValueChange = onCustomWidthChanged,
                            label = { Text(stringResource(R.string.calibration_custom_width_label)) },
                            placeholder = { Text(stringResource(R.string.calibration_custom_width_hint)) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            trailingIcon = {
                                TextButton(onClick = onObjectWidthUnitToggled) {
                                    Text(
                                        text = stringResource(
                                            if (state.isCustomWidthInInches) R.string.unit_in
                                            else R.string.unit_mm
                                        ),
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = extended.goldDeep
                                    )
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }

                // Elevated calibration canvas card
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(26.dp),
                    color = extended.card,
                    border = BorderStroke(
                        width = 1.dp,
                        color = if (state.isScaleUnusual) extended.amber else MaterialTheme.colorScheme.outline
                    ),
                    shadowElevation = 2.dp
                ) {
                    Box(modifier = Modifier.padding(vertical = 12.dp)) {
                        CalibrationObjectCanvas(
                            reference = state.selectedReference,
                            referenceMm = state.activeReferenceMm,
                            objectWidthPx = state.objectWidthPx,
                            pxPerMm = state.pxPerMm,
                            hapticsEnabled = hapticsEnabled,
                            onObjectWidthPxChanged = onObjectWidthPxChanged
                        )
                    }
                }

                // Verification bar inside soft tinted card
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = if (state.isScaleUnusual) extended.amberSoft else extended.card,
                    border = BorderStroke(
                        width = 1.dp,
                        color = if (state.isScaleUnusual) Color.Transparent else MaterialTheme.colorScheme.outline
                    )
                ) {
                    Box(modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
                        CalibrationVerificationBar(
                            verificationLinePx = state.verificationLinePx,
                            pxPerMm = state.pxPerMm,
                            isScaleUnusual = state.isScaleUnusual
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))
            }

            // Bottom controls
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StepperCircleButton(
                        symbol = "−",
                        contentDescription = stringResource(R.string.calibration_decrease_cd),
                        onClick = {
                            if (hapticsEnabled) {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            }
                            onNudgePx(-2f)
                        }
                    )
                    Text(
                        text = stringResource(R.string.calibration_fine_adjust),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = muted,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .padding(horizontal = 24.dp)
                            .widthIn(min = 96.dp)
                    )
                    StepperCircleButton(
                        symbol = "+",
                        contentDescription = stringResource(R.string.calibration_increase_cd),
                        onClick = {
                            if (hapticsEnabled) {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            }
                            onNudgePx(2f)
                        }
                    )
                }

                if (state.hasAdjusted) {
                    TextButton(
                        onClick = onResetAdjustment,
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    ) {
                        Text(
                            text = stringResource(R.string.calibration_reset_adjustment),
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.Medium,
                            color = extended.goldDeep
                        )
                    }
                }

                Button(
                    onClick = onSaveClick,
                    enabled = state.canSave,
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
                        text = stringResource(R.string.calibration_done),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                if (state.isCalibrated) {
                    TextButton(
                        onClick = onResetClick,
                        modifier = Modifier
                            .align(Alignment.CenterHorizontally)
                            .height(44.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.calibration_reset),
                            color = extended.coral,
                            fontSize = 14.5.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}