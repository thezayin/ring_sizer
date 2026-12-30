package com.dynasty.ringsizer.features.calibration.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import com.dynasty.ringsizer.core.designsystem.components.RingSizerDialog
import com.dynasty.ringsizer.core.designsystem.components.StepperCircleButton
import com.dynasty.ringsizer.features.calibration.presentation.state.CalibrationState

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
    onResetDismiss: () -> Unit,
    onResetConfirm: () -> Unit,
    onDismissError: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (state.isError) {
        RingSizerDialog(
            title = stringResource(R.string.calibration_error_title),
            body = stringResource(R.string.calibration_error_fallback),
            actions = listOf(
                DialogAction(
                    label = stringResource(R.string.error_close),
                    style = DialogActionStyle.Text,
                    onClick = onDismissError
                )
            ),
            onDismiss = onDismissError
        )
    }

    if (state.showScaleWarningDialog) {
        RingSizerDialog(
            title = stringResource(R.string.calibration_scale_warning_title),
            body = stringResource(R.string.calibration_scale_warning_body),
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

    if (state.showResetDialog) {
        RingSizerDialog(
            title = stringResource(R.string.reset_calibration_title),
            body = stringResource(R.string.reset_calibration_body),
            actions = listOf(
                DialogAction(
                    label = stringResource(R.string.reset_calibration_cancel),
                    style = DialogActionStyle.Main,
                    onClick = onResetDismiss
                ),
                DialogAction(
                    label = stringResource(R.string.reset_calibration_confirm),
                    style = DialogActionStyle.Destructive,
                    onClick = onResetConfirm
                )
            ),
            onDismiss = onResetDismiss,
            dismissOnOutside = false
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
                        contentDescription = stringResource(R.string.calibration_back_cd),
                        tint = MaterialTheme.colorScheme.onBackground
                    )
                }
                Text(
                    text = stringResource(R.string.calibration_title),
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                if (showIntro) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = stringResource(
                                when (activeMode) {
                                    CalibrationMode.CARD -> R.string.calibration_heading_card
                                    CalibrationMode.COIN -> R.string.calibration_heading_coin
                                    CalibrationMode.OBJECT -> R.string.calibration_heading_object
                                }
                            ),
                            fontSize = 30.sp,
                            lineHeight = 34.sp,
                            fontWeight = FontWeight.Light,
                            letterSpacing = (-0.6).sp,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = stringResource(
                                when (activeMode) {
                                    CalibrationMode.CARD -> R.string.calibration_body_card
                                    CalibrationMode.COIN -> R.string.calibration_body_coin
                                    CalibrationMode.OBJECT -> R.string.calibration_body_object
                                }
                            ),
                            fontSize = 15.sp,
                            lineHeight = 22.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                CalibrationModeSegmentedControl(
                    selected = activeMode,
                    onSelect = { mode ->
                        val nextRef = when (mode) {
                            CalibrationMode.CARD -> CalibrationReference.PAYMENT_CARD
                            CalibrationMode.COIN -> CalibrationReference.US_QUARTER
                            CalibrationMode.OBJECT -> CalibrationReference.KNOWN_OBJECT
                        }
                        onReferenceSelected(nextRef)
                    }
                )

                if (activeMode == CalibrationMode.COIN) {
                    CalibrationReferenceChipRow(
                        selected = state.selectedReference,
                        onSelect = onReferenceSelected
                    )
                    if (state.selectedReference == CalibrationReference.UK_1_POUND) {
                        Text(
                            text = stringResource(R.string.calibration_uk_pound_hint),
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                if (activeMode == CalibrationMode.OBJECT) {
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
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Spacer(modifier = Modifier.weight(1f))

                CalibrationObjectCanvas(
                    reference = state.selectedReference,
                    referenceMm = state.activeReferenceMm,
                    objectWidthPx = state.objectWidthPx,
                    pxPerMm = state.pxPerMm,
                    onObjectWidthPxChanged = onObjectWidthPxChanged
                )

                CalibrationVerificationBar(
                    verificationLinePx = state.verificationLinePx,
                    pxPerMm = state.pxPerMm,
                    isScaleUnusual = state.isScaleUnusual
                )

                Spacer(modifier = Modifier.weight(1f))
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StepperCircleButton(
                        symbol = "−",
                        contentDescription = stringResource(R.string.calibration_decrease_cd),
                        onClick = { onNudgePx(-2f) }
                    )
                    Text(
                        text = stringResource(R.string.calibration_fine_adjust),
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .padding(horizontal = 24.dp)
                            .widthIn(min = 96.dp)
                    )
                    StepperCircleButton(
                        symbol = "+",
                        contentDescription = stringResource(R.string.calibration_increase_cd),
                        onClick = { onNudgePx(2f) }
                    )
                }

                if (state.hasAdjusted) {
                    TextButton(
                        onClick = onResetAdjustment,
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    ) {
                        Text(
                            text = stringResource(R.string.calibration_reset_adjustment),
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val dotColor = when {
                        state.isCalibrated -> MaterialTheme.colorScheme.primary
                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                    }
                    val statusText = when {
                        state.isCalibrated -> stringResource(R.string.calibration_status_done)
                        state.hasAdjusted -> stringResource(R.string.calibration_status_adjusted)
                        else -> stringResource(R.string.calibration_status_not_yet)
                    }
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(dotColor)
                    )
                    Text(
                        text = statusText,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Button(
                    onClick = onSaveClick,
                    enabled = state.canSave,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.onBackground,
                        contentColor = MaterialTheme.colorScheme.background
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                ) {
                    Text(
                        text = stringResource(R.string.calibration_done),
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Medium
                    )
                }

                if (state.isCalibrated) {
                    TextButton(
                        onClick = onResetClick,
                        modifier = Modifier
                            .align(Alignment.CenterHorizontally)
                            .height(48.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.calibration_reset),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 15.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CalibrationModeSegmentedControl(
    selected: CalibrationMode,
    onSelect: (CalibrationMode) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp))
            .padding(3.dp),
        horizontalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        CalibrationMode.entries.forEach { mode ->
            val isSelected = mode == selected
            val labelRes = when (mode) {
                CalibrationMode.CARD -> R.string.calibration_seg_card
                CalibrationMode.COIN -> R.string.calibration_seg_coin
                CalibrationMode.OBJECT -> R.string.calibration_seg_object
            }
            Surface(
                onClick = { onSelect(mode) },
                shape = RoundedCornerShape(9.dp),
                color = if (isSelected) MaterialTheme.colorScheme.surfaceVariant else Color.Transparent,
                modifier = Modifier
                    .weight(1f)
                    .height(44.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = stringResource(labelRes),
                        fontSize = 15.sp,
                        fontWeight = if (isSelected) FontWeight.Medium else FontWeight.Normal,
                        color = if (isSelected) {
                            MaterialTheme.colorScheme.onBackground
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    )
                }
            }
        }
    }
}